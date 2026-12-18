/* CspProviderImpl.java

	Purpose:

	Description:

    History:
            Fri Nov 29 16:57:21 CST 2025, Created by peakerlee

Copyright (C) 2025 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.http;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.util.Configuration;
import org.zkoss.zk.ui.util.CspProvider;

/**
 * The default {@link org.zkoss.zk.ui.util.CspProvider}, which sends a
 * Content Security Policy (CSP) header built from the {@link Configuration}.
 *
 * <p>The header starts from a built-in policy:
 * <pre>{@code
 * script-src 'self' 'unsafe-inline' 'unsafe-eval'; style-src 'self' 'unsafe-inline';
 * img-src 'self' data: https:; font-src 'self'; connect-src 'self';
 * frame-ancestors 'none';
 * }</pre>
 * The policy of {@link Configuration#getCspPolicy} is merged into it: the values
 * of a directive are added to the values of the same built-in directive, and a
 * directive that the built-in policy lacks is appended. A value of the built-in
 * policy is therefore never removed, except {@code 'unsafe-inline'} of
 * {@code script-src} in strict-dynamic mode. Only the directives it knows are
 * recognized, and the tokens {@code 'nonce-{nonce}'} and {@code 'strict-dynamic'}
 * in the custom policy are dropped, because this class adds them.
 *
 * <p>In strict-dynamic mode ({@link Configuration#isCspStrictDynamicEnabled}),
 * {@code script-src} also gets {@code 'unsafe-hashes'} with the hashes of
 * {@code javascript:;} and {@code javascript:void(0);}, {@code 'strict-dynamic'} and
 * {@code 'nonce-<nonce>'} (see {@link #getCspNonce}). {@code 'unsafe-inline'} is
 * kept only if the custom policy lists it.
 *
 * @author peakerlee
 */
public class CspProviderImpl implements CspProvider {
    /** The execution attribute holding the per-request nonce. Renaming it silently turns
     * every <code>${cspNonce}</code> expression into an empty string.
     */
    private static final String ATTR_ZK_CSP_NONCE = "cspNonce";
    private static final Set<String> CSP_DIRECTIVE = Set.of(
        "default-src",
        "script-src",
        "script-src-elem",
        "script-src-attr",
        "style-src",
        "style-src-elem",
        "style-src-attr",
        "img-src",
        "media-src",
        "font-src",
        "connect-src",
        "object-src",
        "embed-src",
        "child-src",
        "frame-src",
        "frame-ancestors",
        "form-action",
        "base-uri",
        "manifest-src",
        "worker-src",
        "prefetch-src",
        "navigate-to",
        "report-uri",
        "report-to",
        "upgrade-insecure-requests",
        "block-all-mixed-content",
        "require-sri-for",
        "sandbox",
        "trusted-types",
        "fenced-frame-src",
        "plugin-types",
        "disown-opener"
    );
    private static final String DEFAULT_POLICY =
        "script-src 'self' 'unsafe-inline' 'unsafe-eval'; "
        + "style-src 'self' 'unsafe-inline'; "
        + "img-src 'self' data: https:; "
        + "font-src 'self'; "
        + "connect-src 'self'; "
        + "frame-ancestors 'none';";

    private static final Set<String> DYNAMIC_TOKENS = Set.of(
            "'nonce-{nonce}'",
            "'strict-dynamic'"
    );

    /** Tokens {@link #DEFAULT_POLICY} carries for the non-strict fallback that strict-dynamic
     * drops — the nonce already authorises every script ZK emits; kept only if the application
     * listed the token itself in {@code <csp-policy>}.
     * <p>{@code 'unsafe-eval'} is deliberately absent: ZK and EE still need {@code eval()}.
     */
    private static final Set<String> UNSAFE_SCRIPT_TOKENS = Set.of(
            "'unsafe-inline'"
    );

    /**
     * {@inheritDoc}
     *
     * <p>Nothing is set if {@link Configuration#isCspEnabled} is false. In
     * report-only mode, the header is {@code Content-Security-Policy-Report-Only}
     * and {@link Configuration#getCspReportURI}, if not empty, is appended as
     * {@code report-uri}; otherwise it is {@code Content-Security-Policy}, without
     * the report URI.
     */
    public void setCspHeader(Execution exec, Configuration config) {
        boolean cspEnable = config.isCspEnabled(),
                cspStrictDynamicEnabled = config.isCspStrictDynamicEnabled();

        if (!cspEnable)
            return;

        String customizePolicy = config.getCspPolicy();
        if (config.isCspReportOnly()) {
            exec.setResponseHeader(
                "Content-Security-Policy-Report-Only",
                convertHeader(customizePolicy, cspStrictDynamicEnabled, config.getCspReportURI()));
        } else {
            exec.setResponseHeader(
                "Content-Security-Policy",
                convertHeader(customizePolicy, cspStrictDynamicEnabled, null));
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>The nonce is 32 random bytes in Base64, kept as the execution attribute
     * {@code cspNonce} (so {@code ${cspNonce}} in a page gets it), and the same
     * for the whole execution.
     *
     * @throws NullPointerException if there is no current execution
     */
    public String getCspNonce() {
        Execution exec = Executions.getCurrent();
        String nonce = (String) exec.getAttribute(ATTR_ZK_CSP_NONCE);
        if (nonce == null) {
            byte[] nonceBytes = new byte[32];
            new java.security.SecureRandom().nextBytes(nonceBytes);
            nonce = java.util.Base64.getEncoder().encodeToString(nonceBytes);
            exec.setAttribute(ATTR_ZK_CSP_NONCE, nonce);
        }
        return nonce;
    }

    private String convertHeader(String policy, boolean cspStrictDynamicEnabled, String cspReportURI) {
        Map<String, Set<String>> customMap = policy == null || policy.isBlank() ? Map.of()
                : parsePolicyToMap(policy);
        Map<String, Set<String>> cspMap = mergePolicies(customMap);
        // tokens the application spelled out itself are kept as-is
        StringBuilder cspHeader = generateHeader(cspMap, cspStrictDynamicEnabled,
                customMap.getOrDefault("script-src", Set.of()));
        if (cspReportURI != null && !cspReportURI.isEmpty())
            cspHeader.append("report-uri ").append(cspReportURI).append("; ");
        return cspHeader.toString().trim();
    }

    private Map<String, Set<String>> mergePolicies(Map<String, Set<String>> customMap) {
        Map<String, Set<String>> cspMap = parsePolicyToMap(DEFAULT_POLICY);
        for (Map.Entry<String, Set<String>> entry : customMap.entrySet()) {
            cspMap.computeIfAbsent(entry.getKey(), k -> new LinkedHashSet<>())
                    .addAll(entry.getValue());
        }
        return cspMap;
    }

    private StringBuilder generateHeader(Map<String, Set<String>> cspMap, boolean cspStrictDynamicEnabled,
            Set<String> requestedScriptTokens) {
        StringBuilder cspHeader = new StringBuilder();
        for (Map.Entry<String, Set<String>> entry : cspMap.entrySet()) {
            if ("script-src".equals(entry.getKey()) && cspStrictDynamicEnabled) {
                Set<String> scriptValues = new LinkedHashSet<>(entry.getValue());
                for (String unsafe : UNSAFE_SCRIPT_TOKENS)
                    if (!requestedScriptTokens.contains(unsafe))
                        scriptValues.remove(unsafe);
                // ZK-6055: in dynamic mode need add unsafe-hashes and whitelist for javascript:void(0);
                cspHeader.append(entry.getKey())
                        .append(" ")
                        .append(String.join(" ", scriptValues))
                        .append(" 'unsafe-hashes' ")
                        .append("'sha256-lfXlPY3+MCPOPb4mrw1Y961+745U3WlDQVcOXdchSQc=' ")
                        .append("'sha256-kbHtQyYDQKz4SWMQ8OHVol3EC0t3tHEJFPCSwNG9NxQ='");
                addStrictDynamic(cspHeader);
            } else {
                cspHeader.append(entry.getKey())
                        .append(" ")
                        .append(String.join(" ", entry.getValue()));
            }
            cspHeader.append("; ");
        }
        return cspHeader;
    }

    private void addStrictDynamic(StringBuilder cspHeader) {
        cspHeader.append(" 'strict-dynamic'").append(" 'nonce-").append(getCspNonce()).append("'");
    }

    private static Map<String, Set<String>> parsePolicyToMap(String policy) {
        Map<String, Set<String>> cspMap = new LinkedHashMap<>();
        String[] tokens = policy.replaceAll(";", " ").split("\\s+");

        String currentDirective = null;
        Set<String> currentValues = new LinkedHashSet<>();

        for (String token : tokens) {
            if (CSP_DIRECTIVE.contains(token)) {
                if (currentDirective != null)
                    cspMap.put(currentDirective, currentValues);
                currentDirective = token;
                currentValues = new LinkedHashSet<>();
            } else
                if (!DYNAMIC_TOKENS.contains(token))
                    currentValues.add(token);
        }

        if (currentDirective != null)
            cspMap.put(currentDirective, currentValues);
        return cspMap;
    }
}
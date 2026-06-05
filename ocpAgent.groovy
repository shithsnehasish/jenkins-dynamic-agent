// vars/ocpAgent.groovy
//
// Convenience wrapper: runs a closure on a dynamic pod agent in the named cluster,
// resolving serverUrl / namespace / credentials / CA cert from the registry.
//
// Usage in a scripted or declarative `script {}` block:
//
//   ocpAgent('cluster3') {
//       sh 'oc version'
//       sh './build.sh'
//   }
//
// Optional overrides:
//   ocpAgent('cluster3', label: 'my-label', extraContainers: '''...''') { ... }

def call(String clusterName, Map opts = [:], Closure body) {
    def cfg   = ocpClusters.get(clusterName)
    def label = opts.label ?: "ocp-${clusterName}-${UUID.randomUUID().toString()[0..7]}"
    def yaml  = ocpPodYaml(cfg, opts)

    // Build the podTemplate args dynamically.
    def ptArgs = [
        cloud        : opts.cloud ?: clusterName,  // arbitrary name; need not pre-exist
        label        : label,
        yaml         : yaml,
        serverUrl    : cfg.serverUrl,
        namespace    : cfg.namespace,
        credentialsId: cfg.credentialsId
    ]
    if (cfg.disableHttpsCertCheck) {
        ptArgs.serverCertificate = ''          // ignored when skipping TLS verify
        // The kubernetes plugin reads "disable cert check" at the cloud level;
        // when defining inline, prefer providing serverCertificate (CA) instead.
    }

    podTemplate(ptArgs) {
        node(label) {
            body()
        }
    }
}

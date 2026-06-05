// vars/ocpPodYaml.groovy
//
// Builds the Pod spec (as a YAML string) for a dynamic agent.
// Usage:
//   def yaml = ocpPodYaml(cfg)                          // default single jnlp container
//   def yaml = ocpPodYaml(cfg, extraContainers: '...')  // append your own containers
//
// `cfg` is the map returned by ocpClusters.get(name).

String call(Map cfg, Map opts = [:]) {
    def d = cfg.defaults ?: [:]
    def image       = opts.agentImage    ?: d.agentImage    ?: 'jenkins/inbound-agent:latest'
    def reqCpu      = opts.requestCpu     ?: d.jnlpResourceRequestCpu    ?: '200m'
    def reqMem      = opts.requestMemory  ?: d.jnlpResourceRequestMemory ?: '256Mi'
    def limCpu      = opts.limitCpu       ?: d.jnlpResourceLimitCpu      ?: '500m'
    def limMem      = opts.limitMemory    ?: d.jnlpResourceLimitMemory   ?: '512Mi'
    def extra       = opts.extraContainers ? "\n${opts.extraContainers}" : ''

    return """\
apiVersion: v1
kind: Pod
metadata:
  labels:
    jenkins: agent
    jenkins-cluster: ${cfg.name}
spec:
  containers:
    - name: jnlp
      image: ${image}
      resources:
        requests:
          cpu: ${reqCpu}
          memory: ${reqMem}
        limits:
          cpu: ${limCpu}
          memory: ${limMem}${extra}
"""
}

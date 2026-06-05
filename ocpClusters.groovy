// vars/ocpClusters.groovy
//
// Loads the cluster registry from resources/ocp/clusters.yaml.
// Usage:
//   def cfg   = ocpClusters.get(params.CLUSTER)   // -> map for one cluster
//   def names = ocpClusters.names()               // -> ['cluster1', 'cluster2', ...]
//   def all   = ocpClusters.all()                 // -> full parsed yaml

import org.yaml.snakeyaml.Yaml

// Internal: parse the resource file once.
private Map _load() {
    def text = libraryResource('ocp/clusters.yaml')
    return new Yaml().load(text)
}

// Return the config map for a single cluster, with validation.
Map get(String name) {
    if (!name?.trim()) {
        error "ocpClusters.get(): cluster name is null or empty"
    }
    def data = _load()
    def cluster = data.clusters?.get(name)
    if (cluster == null) {
        error "ocpClusters.get(): unknown cluster '${name}'. Known: ${data.clusters?.keySet()}"
    }
    // attach defaults so callers always get image/resource hints
    cluster.defaults = data.defaults ?: [:]
    cluster.name = name
    return cluster
}

// List all configured cluster names (handy for parameter choices).
List<String> names() {
    def data = _load()
    return new ArrayList<>(data.clusters.keySet())
}

// Full parsed registry.
Map all() {
    return _load()
}

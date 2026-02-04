
def call(Map args = [:]) {
  def manifestsDir = args.manifestsDir ?: 'k8s'
  def imageTag = args.imageTag ?: 'latest'
  def overlay = args.overlay ?: null

  if (overlay) {
    sh "kubectl apply -k ${manifestsDir}/kustomize/overlays/${overlay}"
  } else {
    sh "kubectl apply -f ${manifestsDir}/namespace.yaml"
    sh "kubectl apply -f ${manifestsDir}/config.yaml"
    sh "kubectl apply -f ${manifestsDir}/postgres/postgres.yaml"
    sh "kubectl apply -f ${manifestsDir}/services"
  }

  // update image tags
  def services = ['auth-service', 'accounts-service', 'ledger-service', 'payments-service', 'kyc-service', 'loans-service', 'cards-service', 'limits-service', 'audit-service', 'reports-service', 'fraud-service', 'analytics-service']
  for (svc in services) {
    sh "kubectl -n banking set image deployment/${svc} ${svc}=${env.REGISTRY}/${svc}:${imageTag}"
  }
}

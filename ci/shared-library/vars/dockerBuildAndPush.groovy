def call(Map args = [:]) {
  def serviceName = args.serviceName
  def serviceDir = args.serviceDir ?: '.'
  def registry = env.REGISTRY
  def image = "${registry}/${serviceName}:${env.IMAGE_TAG}"

  sh "docker build -t ${image} ${serviceDir}"
  sh "docker push ${image}"
}

def call(Map args = [:]) {
  def serviceDir = args.serviceDir ?: '.'
  sh "mvn -q -f ${serviceDir}/pom.xml -DskipTests package"
}

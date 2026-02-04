@Library('bank-shared-lib') _

pipeline {
  agent any
  options {
    timestamps()
  }
  environment {
    REGISTRY = "${ECR_REGISTRY}"
    IMAGE_TAG = "${BUILD_NUMBER}"
  }
  stages {
    stage('Test & Build') {
      steps {
        script {
          def services = ['auth-service', 'accounts-service', 'ledger-service', 'payments-service', 'kyc-service', 'loans-service', 'cards-service', 'limits-service', 'audit-service', 'reports-service', 'fraud-service', 'analytics-service']
          for (svc in services) {
            buildService(serviceDir: "services/${svc}")
          }
        }
      }
    }
    stage('Docker Build & Push') {
      steps {
        script {
          def services = ['auth-service', 'accounts-service', 'ledger-service', 'payments-service', 'kyc-service', 'loans-service', 'cards-service', 'limits-service', 'audit-service', 'reports-service', 'fraud-service', 'analytics-service']
          for (svc in services) {
            dockerBuildAndPush(serviceName: svc, serviceDir: "services/${svc}")
          }
        }
      }
    }
    stage('Deploy to K8s') {
      when {
        branch 'main'
      }
      steps {
        script {
          deployK8s(manifestsDir: "k8s", imageTag: IMAGE_TAG, overlay: "prod")
        }
      }
    }
  }
}

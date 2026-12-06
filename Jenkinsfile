pipeline {
    agent {
        label 'oracle-host-agent'
    }

    stages {
        stage('Build and Test') {
            when {
                anyOf {
                    changeRequest()
                    branch 'main'
                }
            }
            stages {
                stage('Lint and Format') {
                    steps {
                        sh 'bash ci/lint-and-format.sh'
                    }
                }

                stage('Unit Tests') {
                    steps {
                        sh 'bash ci/test.sh'
                    }
                }

                stage('SonarQube Analysis') {
                    steps {
                        withSonarQubeEnv('SonarQube') {
                            withEnv(["SONAR_USER_HOME=${env.WORKSPACE}/.sonar"]) {
                                sh 'bash ci/sonar.sh'
                            }
                        }

                        timeout(time: 5, unit: 'MINUTES') {
                            waitForQualityGate abortPipeline: true
                        }
                    }
                }

                stage('Deploy to GitHub Packages') {
                    when {
                        branch 'main'
                    }
                    environment {
                        GITHUB_CREDS = credentials('github-package-creds')
                    }
                    steps {
                        sh 'bash ci/deploy.sh'
                    }
                    post {
                        always {
                            sh 'rm -f settings.xml || true'
                        }
                    }
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/*-reports/*.xml'
        }
        success {
            echo 'Pipeline completed successfully!'
        }
        failure {
            echo 'Pipeline failed. Check the logs.'

            mail to: 'eyad.m.sharkawy@gmail.com',
            subject: "FAILED: Job '${env.JOB_NAME}' [Build #${env.BUILD_NUMBER}]",
            body: "Your Jenkins pipeline failed on branch '${env.BRANCH_NAME}'. Check the logs at ${env.BUILD_URL}"
        }
    }
}

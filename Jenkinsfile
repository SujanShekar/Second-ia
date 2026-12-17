pipeline {
    agent any

    tools {
        jdk 'JDK17'
        maven 'Maven3'
    }

    environment {
        // CHANGE THESE TWO
        IMAGE_NAME = 'YOUR_DOCKERHUB_USERNAME/second-ia'
        REPO_URL   = 'https://github.com/YOUR_USER/Second-ia.git'
        IMAGE_TAG  = "${BUILD_NUMBER}"
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main', url: "${REPO_URL}"
                // private repo? add:  credentialsId: 'github-creds'
            }
        }

        stage('Build & Test') {
            steps {
                bat 'mvn clean verify'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('SonarQube + Docker Hub') {
            parallel {

                stage('SonarQube') {
                    steps {
                        withSonarQubeEnv('sonarqube') {
                            bat 'mvn sonar:sonar -Dsonar.projectKey=Second-ia -Dsonar.projectName=Second-ia'
                        }
                        timeout(time: 5, unit: 'MINUTES') {
                            waitForQualityGate abortPipeline: true
                        }
                    }
                }

                stage('Docker Hub') {
                    steps {
                        bat 'docker build -t %IMAGE_NAME%:%IMAGE_TAG% -t %IMAGE_NAME%:latest .'
                        withCredentials([usernamePassword(credentialsId: 'dockerhub-creds',
                                                          usernameVariable: 'DH_USER',
                                                          passwordVariable: 'DH_PASS')]) {
                            bat 'docker login -u %DH_USER% -p %DH_PASS%'
                            bat 'docker push %IMAGE_NAME%:%IMAGE_TAG%'
                            bat 'docker push %IMAGE_NAME%:latest'
                        }
                    }
                }
            }
        }
    }

    post {
        always {
            bat(script: 'docker logout', returnStatus: true)
        }
        success { echo "Done: SonarQube passed and ${IMAGE_NAME}:${IMAGE_TAG} pushed" }
        failure { echo 'Pipeline failed, check the stage logs.' }
    }
}

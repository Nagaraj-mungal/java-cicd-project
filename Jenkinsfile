
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        DOCKERHUB_REPO = 'nagarajmungal001/java-cicd-project'
        DOCKER_EXE = 'C:\\Users\\Nagaraj\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin\\docker.exe'
        KUBECTL_EXE = 'C:\\Users\\Nagaraj\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin\\kubectl.exe'
        JAVA_HOME = 'C:\\Program Files\\Eclipse Adoptium\\jdk-21.0.13.10002-hotspot'
        MAVEN_CMD = 'C:\\Program Files\\apache-maven-3.10.2\\bin\\mvn.cmd'
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Checking out source code from GitHub'
                checkout scm
            }
        }

        stage('Maven Build and Test') {
            steps {
                bat '''
                    set "PATH=%JAVA_HOME%\\bin;%PATH%"
                    call "%MAVEN_CMD%" clean verify
                '''
            }
        }

        stage('Docker Build') {
            steps {
                bat '''
                    "%DOCKER_EXE%" build -t %DOCKERHUB_REPO%:%BUILD_NUMBER% .
                '''
            }
        }

        stage('Docker Hub Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKERHUB_USER',
                        passwordVariable: 'DOCKERHUB_TOKEN'
                    )
                ]) {
                    bat '''
                        echo %DOCKERHUB_TOKEN% | "%DOCKER_EXE%" login -u %DOCKERHUB_USER% --password-stdin
                        "%DOCKER_EXE%" push %DOCKERHUB_REPO%:%BUILD_NUMBER%
                        "%DOCKER_EXE%" logout
                    '''
                }
            }
        }

        stage('Kubernetes Deploy') {
            steps {
                withCredentials([
                    file(
                        credentialsId: 'minikube-kubeconfig',
                        variable: 'KUBECONFIG_FILE'
                    )
                ]) {
                    bat '''
                        set "KUBECONFIG=%KUBECONFIG_FILE%"

                        "%KUBECTL_EXE%" set image deployment/java-cicd-deployment java-cicd-container=%DOCKERHUB_REPO%:%BUILD_NUMBER%

                        "%KUBECTL_EXE%" set env deployment/java-cicd-deployment APP_VERSION=%BUILD_NUMBER%

                        "%KUBECTL_EXE%" rollout status deployment/java-cicd-deployment --timeout=180s
                    '''
                }
            }
        }

        stage('Verify Deployment') {
            steps {
                withCredentials([
                    file(
                        credentialsId: 'minikube-kubeconfig',
                        variable: 'KUBECONFIG_FILE'
                    )
                ]) {
                    bat '''
                        set "KUBECONFIG=%KUBECONFIG_FILE%"

                        echo ===== DEPLOYMENT STATUS =====
                        "%KUBECTL_EXE%" get deployments

                        echo ===== POD STATUS =====
                        "%KUBECTL_EXE%" get pods

                        echo ===== SERVICE STATUS =====
                        "%KUBECTL_EXE%" get services

                        echo ===== APPLICATION VERSION =====
                        "%KUBECTL_EXE%" get deployment java-cicd-deployment -o yaml
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'CI/CD pipeline completed successfully!'
        }
        failure {
            echo 'CI/CD pipeline failed. Check the Console Output.'
        }
    }
}


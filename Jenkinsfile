pipeline {
    agent any

    environment {
        IMAGE = 'tahayassinesnoussi_4actuariat_appgestiondesprojets'
    }

    stages {

        // 1. GIT
        stage('GIT') {
            steps {
                checkout scm
            }
        }

        // 2. BUILD BACKEND
        stage('Build') {
            steps {
                dir('backend') {
                    sh 'mvn clean compile'
                }
            }
        }

        // 3. TESTS
        stage('Tests et JaCoCo') {
            steps {
                dir('backend') {
                    sh 'mvn -B clean verify'
                }
            }
        }

        // 4. SONARQUBE ANALYSIS
        stage('SonarQube') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh 'mvn sonar:sonar'
                    }
                }
            }
        }

        // 5. QUALITY GATE
        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        // 6. PACKAGE
        stage('Package') {
            steps {
                dir('backend') {
                    sh 'mvn -DskipTests package'
                }
            }
        }

        // 7. VERIFICATION KUBERNETES
        stage('Kubernetes - Vérification') {
            steps {
                sh 'kubectl get nodes'
            }
        }

        // 8. BUILD DES IMAGES + CHARGEMENT DANS MINIKUBE
        stage('Docker - Build des images') {
            steps {
                sh 'docker build --label app=projets -t ${IMAGE}-backend:$BUILD_NUMBER ./backend'
                sh 'docker build --label app=projets -t ${IMAGE}-frontend:$BUILD_NUMBER ./frontend'
                sh 'docker save ${IMAGE}-backend:$BUILD_NUMBER ${IMAGE}-frontend:$BUILD_NUMBER | docker exec -i minikube docker load'
                sh 'docker rmi ${IMAGE}-backend:$BUILD_NUMBER ${IMAGE}-frontend:$BUILD_NUMBER'
            }
        }

        // 9. DEPLOIEMENT KUBERNETES
        stage('Kubernetes - Déploiement') {
            steps {
                sh 'sed "s/IMAGE_TAG/$BUILD_NUMBER/g" k8s/app.yaml | kubectl apply -f -'
                sh 'kubectl rollout status deployment/mysql -n devops --timeout=300s'
                sh 'kubectl rollout status deployment/spring -n devops --timeout=300s'
                sh 'kubectl rollout status deployment/frontend -n devops --timeout=120s'
                sh 'kubectl get pods,svc -n devops'
            }
        }

        // 10. HEALTH CHECK
        stage('Test de santé') {
            steps {
                sh 'curl -sf --retry 30 --retry-delay 5 --retry-all-errors http://localhost:8083/entreprise/all'
            }
        }

        // 11. MONITORING
        stage('Monitoring') {
            steps {
                sh 'docker compose -p monitoring -f monitoring/docker-compose.yml up -d --force-recreate'
                sh 'curl -sf --retry 20 --retry-delay 3 --retry-all-errors http://localhost:9090/-/healthy'
            }
        }
    }

    post {
        success {
            sh 'docker exec minikube docker image prune -af --filter label=app=projets || true'
        }
        failure {
            sh 'kubectl get pods -n devops || true'
            sh 'kubectl logs -n devops deployment/spring --tail=100 || true'
        }
    }
}
pipeline {
    agent any

    options {
        disableConcurrentBuilds()
    }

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
            }
        }

        // PUSH VERS DOCKER HUB
        stage('Docker Hub - Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub', usernameVariable: 'DH_USER', passwordVariable: 'DH_TOKEN')]) {
                    sh '''
                        echo "$DH_TOKEN" | docker login -u "$DH_USER" --password-stdin
                        for s in backend frontend; do
                            for tag in $BUILD_NUMBER latest; do
                                docker tag $IMAGE-$s:$BUILD_NUMBER $DH_USER/$IMAGE-$s:$tag
                                docker push $DH_USER/$IMAGE-$s:$tag
                                docker rmi $DH_USER/$IMAGE-$s:$tag
                            done
                            docker rmi $IMAGE-$s:$BUILD_NUMBER
                        done
                    '''
                }
            }
            post {
                always {
                    sh 'docker logout || true'
                }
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

    // NOTIFICATIONS PAR EMAIL (NOTIFY_EMAIL est défini dans Jenkins, Global properties)
    post {
        success {
            sh 'docker exec minikube docker image prune -af --filter label=app=projets || true'
            mail to: env.NOTIFY_EMAIL,
                 subject: "SUCCESS: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                 body: "Le build a réussi.\nDétails : ${env.BUILD_URL}\nApplication : http://192.168.33.10:4200"
        }
        unstable {
            mail to: env.NOTIFY_EMAIL,
                 subject: "UNSTABLE: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                 body: "Build instable.\nDétails : ${env.BUILD_URL}"
        }
        failure {
            sh 'kubectl get pods -n devops || true'
            sh 'kubectl logs -n devops deployment/spring --tail=100 || true'
            mail to: env.NOTIFY_EMAIL,
                 subject: "FAILURE: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                 body: "Le build a échoué.\nConsole : ${env.BUILD_URL}console"
        }
    }
}
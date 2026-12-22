
pipeline {
    agent any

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

        // 7. DOCKER VERIFICATION
        stage('Docker - Vérification') {
            steps {
                sh 'docker --version'
                sh 'docker compose version'
            }
        }

        // 8. DOCKER BUILD
        stage('Docker - Build des images') {
            steps {
                sh 'docker compose build'
            }
        }

        // 9. DOCKER DEPLOYMENT
        stage('Docker - Déploiement') {
            steps {
                sh 'docker compose down || true'
                sh 'docker compose up -d'
                sh 'docker compose ps'
            }
        }

        // 10. HEALTH CHECK
        stage('Test de santé') {
            steps {
                sh '''
                for i in $(seq 1 30); do
                    if curl -sf http://localhost:8083/entreprise/all; then
                        echo ""
                        echo "Backend OK"
                        exit 0
                    fi

                    echo "Attente du backend... ($i/30)"
                    sleep 5
                done

                echo "Le backend ne répond pas"
                exit 1
                '''
            }
        }
    }

    post {
        failure {
            sh 'docker compose logs || true'
        }
    }
}

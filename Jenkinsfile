pipeline {
    agent any

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Docker - Vérification') {
            steps {
                sh 'docker --version'
                sh 'docker compose version'
            }
        }

        stage('Docker - Build des images') {
            steps {
                sh 'docker compose build'
            }
        }

        stage('Docker - Déploiement') {
            steps {
                sh 'docker compose down || true'
                sh 'docker compose up -d'
                sh 'docker compose ps'
            }
        }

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

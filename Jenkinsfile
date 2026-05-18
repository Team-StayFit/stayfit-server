pipeline {
    agent any
    environment {
        // AWS ECR 주소
        ECR_URL = "445567078622.dkr.ecr.ap-northeast-2.amazonaws.com/stayfit-server"
        // 젠킨스 Credentials에 등록한 AWS ID
        AWS_CREDENTIALS_ID = "aws-credentials"
        REGION = "ap-northeast-2"

        CLUSTER_NAME = "stayfit-cluster"
        SERVICE_NAME = "stayfit-task-service-1vs9fro6"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'chmod +x gradlew'
                sh './gradlew clean build -x test'
            }
        }

        stage('Docker Build & Push') {
            steps {
                script {
                    // AWS ECR 로그인 및 이미지 빌드/푸시
                    withAWS(credentials: "${AWS_CREDENTIALS_ID}", region: "${REGION}") {
                        sh "aws ecr get-login-password --region ${REGION} | docker login --username AWS --password-stdin ${ECR_URL}"
                        sh "docker build -t stayfit-server ."
                        sh "docker tag stayfit-server:latest ${ECR_URL}:latest"
                        sh "docker push ${ECR_URL}:latest"
                    }
                }
            }
        }

        stage('Deploy to ECS') {
            steps {
                script {
                    echo 'Updating ECS Service to Latest Image...'
                    withAWS(credentials: "${AWS_CREDENTIALS_ID}", region: "${REGION}") {
                        // 이 명령어가 실행되면 ECS가 ECR에서 새 이미지를 즉시 땡겨옵니다.
                        sh "aws ecs update-service --cluster ${CLUSTER_NAME} --service ${SERVICE_NAME} --force-new-deployment"
                    }
                }
            }
        }
    }
}
pipeline {
    agent any

    stages {
        stage('Checkout') {
            steps {
                // 이미 설정에서 Git을 연결했으므로 자동으로 가져옵니다.
                echo 'Checking out from GitHub...'
            }
        }

        stage('Build') {
            steps {
                echo 'Starting Spring Boot Build...'
                // Gradle 사용 시 권한 부여 후 빌드
                sh 'chmod +x gradlew'
                sh './gradlew clean build -x test'
            }
        }
    }
}
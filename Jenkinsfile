pipeline {
    agent any

    tools {
        // These names match standard Jenkins Global Tool Configuration
        maven 'Maven 3'
        jdk 'JDK 21'
    }

    options {
        // Add timestamps to console output log
        timestamps()
        // Prevent concurrent builds on the same branch if desired
        disableConcurrentBuilds()
    }

    environment {
        APP_NAME = 'employee-management-system'
        JAR_NAME = 'employee-management-system-1.0.0.jar'
    }

    stages {
        stage('Checkout') {
            steps {
                echo "=========================================="
                echo " Stage 1: Checkout Source Code"
                echo "=========================================="
                checkout scm
            }
        }

        stage('Build') {
            steps {
                echo "=========================================="
                echo " Stage 2: Compiling ${env.APP_NAME}"
                echo "=========================================="
                sh 'mvn clean compile'
            }
        }

        stage('Test') {
            steps {
                echo "=========================================="
                echo " Stage 3: Running Unit Tests"
                echo "=========================================="
                sh 'mvn test'
            }
        }

        stage('Package') {
            steps {
                echo "=========================================="
                echo " Stage 4: Packaging Application JAR"
                echo "=========================================="
                sh 'mvn clean package -DskipTests'
            }
        }

        stage('Archive') {
            steps {
                echo "=========================================="
                echo " Stage 5: Archiving Artifacts"
                echo "=========================================="
                archiveArtifacts artifacts: 'target/*.jar', allowEmptyArchive: false
            }
        }
    }

    post {
        always {
            echo "Pipeline Execution Completed."
        }
        success {
            echo "Build Successful! ${env.APP_NAME} artifact archived in target/"
        }
        failure {
            echo "Build Failed! Please check the logs above for errors."
        }
    }
}

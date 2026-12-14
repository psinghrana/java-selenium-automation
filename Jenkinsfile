
pipeline {
    agent any

    stages {

        stage('Checkout') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/psinghrana/java-selenium-automation.git'
            }
        }

        stage('Clean') {
            steps {
                bat 'mvn clean'
            }
        }

        stage('Compile') {
            steps {
                bat 'mvn compile test-compile'
            }
        }

        stage('Execute Selenium Tests') {
            steps {
                bat 'mvn test'
            }
        }
    }

    post {
        always {
            echo 'Publishing test reports...'

            junit allowEmptyResults: true,
                  testResults: 'target/surefire-reports/*.xml'

            publishHTML(target: [
                allowMissing: true,
                alwaysLinkToLastBuild: true,
                keepAll: true,
                reportDir: 'test-output',
                reportFiles: 'ExtentReport.html',
                reportName: 'Selenium Automation Extent Report'
            ])
        }

        success {
            echo 'All pipeline stages completed successfully.'
        }

        failure {
            echo 'Pipeline execution failed. Check the console output.'
        }
    }
}

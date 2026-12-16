
pipeline {

    agent any

    parameters {

        choice(
            name: 'TEST_SUITE',
            choices: ['ALL', 'POSITIVE', 'NEGATIVE', 'REGRESSION'],
            description: 'Select the test suite'
        )
    }

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    stages {

        stage('Checkout') {

            steps {
                checkout scm
            }
        }

        stage('Execute Selenium Tests') {

            steps {

                script {

                    int exitCode = 0

                    try {

                        withEnv([
                            "BROWSER=chrome",
                            "TEST_SUITE=${params.TEST_SUITE}"
                        ]) {

                            exitCode = bat(
                                returnStatus: true,
                                script: 'mvn -B clean test'
                            )
                        }

                    } finally {

                        echo 'Publishing Chrome test results...'

                        junit(
                            allowEmptyResults: true,
                            testResults: 'target/surefire-reports/*.xml'
                        )

                        publishHTML(target: [

                            allowMissing: true,
                            alwaysLinkToLastBuild: true,
                            keepAll: true,

                            reportDir: 'test-output',

                            reportFiles:
                                "ExtentReport-chrome-${params.TEST_SUITE.toLowerCase()}.html",

                            reportName: 'Extent Report - CHROME'

                        ])

                        archiveArtifacts(
                            artifacts: 'test-output/**/*.html,screenshots/**/*.png,target/surefire-reports/*.xml',
                            allowEmptyArchive: true
                        )
                    }

                    if (exitCode != 0) {

                        error(
                            'Chrome execution failed. Check test reports.'
                        )
                    }
                }
            }
        }
    }

    post {

        success {
            echo 'Chrome Selenium Automation Pipeline completed successfully.'
        }

        failure {
            echo 'Pipeline failed. Check console output and test reports.'
        }

        always {
            echo 'Pipeline execution completed.'
        }
    }
}

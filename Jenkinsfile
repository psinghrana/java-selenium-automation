
pipeline {

    agent any

    parameters {

        choice(
            name: 'TEST_SUITE',
            choices: ['ALL', 'POSITIVE', 'NEGATIVE', 'REGRESSION'],
            description: 'Select the test suite'
        )

        choice(
            name: 'BROWSER',
            choices: ['BOTH', 'CHROME', 'EDGE'],
            description: 'Select browser execution'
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

                    def runBrowser = { String browser, boolean isolated ->

                        def executeTests = {

                            checkout scm

                            int exitCode = 0

                            try {

                                withEnv([
                                    "BROWSER=${browser}",
                                    "TEST_SUITE=${params.TEST_SUITE}"
                                ]) {

                                    exitCode = bat(
                                        returnStatus: true,
                                        script: 'mvn -B clean test'
                                    )
                                }

                            } finally {

                                echo "Publishing ${browser} test results..."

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
                                        "ExtentReport-${browser.toLowerCase()}-${params.TEST_SUITE.toLowerCase()}.html",

                                    reportName:
                                        "Extent Report - ${browser.toUpperCase()}"

                                ])

                                archiveArtifacts(
                                    artifacts: 'test-output/**/*.html,screenshots/**/*.png,target/surefire-reports/*.xml',
                                    allowEmptyArchive: true
                                )
                            }

                            if (exitCode != 0) {

                                error(
                                    "${browser} execution failed. Check test reports."
                                )
                            }
                        }

                        if (isolated) {

                            ws("${env.WORKSPACE}@${browser}") {
                                executeTests()
                            }

                        } else {

                            executeTests()
                        }
                    }

                    if (params.BROWSER == 'BOTH') {

                        echo 'Starting parallel Chrome and Edge execution'

                        parallel(

                            CHROME: {
                                runBrowser('chrome', true)
                            },

                            EDGE: {
                                runBrowser('edge', true)
                            },

                            failFast: false
                        )

                    } else {

                        runBrowser(
                            params.BROWSER.toLowerCase(),
                            false
                        )
                    }
                }
            }
        }
    }

    post {

        success {
            echo 'Selenium Automation Pipeline completed successfully.'
        }

        failure {
            echo 'Pipeline failed. Check console output and test reports.'
        }

        always {
            echo 'Pipeline execution completed.'
        }
    }
}

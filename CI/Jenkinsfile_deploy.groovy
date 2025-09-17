def load_smart_cafe_ssh_key() {
    withCredentials([[
                             $class       : "FileBinding",
                             credentialsId: "smart_cafe_ssh_key",
                             variable     : "smart_cafe_ssh_key"
                     ]]) {
        sh "mkdir -p ssh"
        sh "cp ${env.smart_cafe_ssh_key} ssh/smart_cafe"
        sh "chmod 700 ssh"
        sh "chmod 600 ssh/smart_cafe"
    }
}

pipeline {
    agent any
    tools {
        maven '3'
        jdk '24 (OpenJDK)'
    }
    environment {
        pomVersion = readMavenPom().getVersion()
        MAVEN_EXTRA_PROPERTIES = " -ntp -Dorg.slf4j.simpleLogger.log.org.apache.maven.cli.transfer.Slf4jMavenTransferListener=warn"
        registry = "artifactory.local.felix-9029.com/smart_cafe/backend:"
        dockerImage = ''
        ssh_smart_cafe = "ssh -i ssh/smart_cafe -o StrictHostKeyChecking=no -o UserKnownHostsFile=/dev/null smart_cafe@server"
    }
    stages {
        stage('Version') {
            when {
                anyOf {
                    branch 'master'
                }
            }
            steps {
                script {
                    properties([
                            parameters([
                                    string(
                                            defaultValue: '1.0.0',
                                            name: 'version',
                                            trim: true
                                    )
                            ])
                    ])
                }
                withCredentials([usernamePassword(credentialsId: 'build_62316ea7758f8b',
                        usernameVariable: 'SMART_CAFE_BUILD_USER',
                        passwordVariable: 'SMART_CAFE_BUILD_PWD')]) {
                    sh "mvn --batch-mode -q versions:set versions:update-child-modules versions:commit -DnewVersion=\"${params.version}\" ${MAVEN_EXTRA_PROPERTIES}"
                }
            }
        }

        stage('Build application') {
            steps {
                sh 'mvn clean package ${MAVEN_EXTRA_PROPERTIES}'
                withCredentials([[
                                         $class       : "FileBinding",
                                         credentialsId: "smart_cafe_ssh_key",
                                         variable     : "smart_cafe_ssh_key"
                                 ]]) {
                    sh "mkdir -p ssh"
                    sh "cp ${env.smart_cafe_ssh_key} ssh/smart_cafe"
                    sh "chmod 700 ssh"
                    sh "chmod 600 ssh/smart_cafe"
                }
            }
        }

        stage('Build image and Push to Artifactory') {
            when {
                expression {
                    currentBuild.result == null || currentBuild.result == 'SUCCESS'
                }
            }
            steps {
                withCredentials([usernamePassword(credentialsId: 'build_62316ea7758f8b',
                        usernameVariable: 'SMART_CAFE_BUILD_USER',
                        passwordVariable: 'SMART_CAFE_BUILD_PWD')]) {
                    script {
                        dockerImage = docker.build registry + pomVersion
                        docker.withRegistry('https://artifactory.local.felix-9029.com', 'build_62316ea7758f8b') {
                            dockerImage.push()
                            if (env.BRANCH_NAME == ("master")) {
                                dockerImage.push('stable')
                            }
                            if (env.BRANCH_NAME.contains("dev")) {
                                dockerImage.push('latest')
                            }
                        }
                    }
                }
            }
        }

        stage('deploy on VM') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'build_62316ea7758f8b',
                        usernameVariable: 'SMART_CAFE_BUILD_USER',
                        passwordVariable: 'SMART_CAFE_BUILD_PWD')]) {
                    script {
                        load_smart_cafe_ssh_key()
                        if (env.BRANCH_NAME == ("master")) {
                            folder = "master"
                            version = "stable"
                        }
                        if (env.BRANCH_NAME.contains("rc")) {
                            folder = "rc"
                            version = params.version
                        }
                        if (env.BRANCH_NAME.contains("dev")) {
                            folder = "dev"
                            version = "latest"
                        }
                        if (env.BRANCH_NAME.contains("feature") || env.BRANCH_NAME.contains("bugfix") || env.BRANCH_NAME.contains("task")) {
                            folder = "all_branches"
                            version = pomVersion
                            sh "${ssh_smart_cafe} 'cd docker/${folder} && docker compose down'"
                        }
                        sh "${ssh_smart_cafe} 'docker login -u ${SMART_CAFE_BUILD_USER} -p ${SMART_CAFE_BUILD_PWD} artifactory.local.felix-9029.com'"
                        sh "${ssh_smart_cafe} 'cd docker/${folder} && SMART_CAFE_VERSION=${version} docker compose pull && SMART_CAFE_VERSION=${version} docker compose up -d'"
                    }
                }
            }
        }
    }
}
pipeline {
    agent {
        label 'centos'
    }
    tools {
        maven '3'
        jdk '24 (OpenJDK)'
    }

    environment {
        MAVEN_EXTRA_PROPERTIES = " -ntp -Dorg.slf4j.simpleLogger.log.org.apache.maven.cli.transfer.Slf4jMavenTransferListener=warn"
    }

    stages {

        stage('package') {
            steps {
                sh 'mvn clean package ${MAVEN_EXTRA_PROPERTIES}'
            }
        }

        stage('integration test') {
            steps {
                sh 'podman system service --time 0 unix:///tmp/podman.sock &'
                sh 'mvn docker:build -P jenkins-IT ${MAVEN_EXTRA_PROPERTIES}'
                sh 'mvn docker:start -P jenkins-IT ${MAVEN_EXTRA_PROPERTIES}'
                sh 'mvn surefire:test -B -P jenkins-IT ${MAVEN_EXTRA_PROPERTIES} -DintegrationTestDriver=jenkins -DintegrationTestUrl=http://smart_cafe_backend:8080'
                sh 'mvn docker:stop -P jenkins-IT ${MAVEN_EXTRA_PROPERTIES}'
            }
        }

        stage('Sonar') {
            steps {
                sh 'mvn sonar:sonar \
                    -Dsonar.projectKey=SMART-CAFE-1 \
                    -Dsonar.host.url=https://sonarqube.local.felix-9029.com \
                    -Dsonar.login=___\
                    -Dsonar.branch.name=${BRANCH_NAME}\
                    -B ${MAVEN_EXTRA_PROPERTIES}'
            }
        }
    }
}
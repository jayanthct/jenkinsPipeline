pipeline {
  agent any

  options {
    timestamps()
    disableConcurrentBuilds()
    buildDiscarder(logRotator(numToKeepStr: '20'))
  }

  environment {
    APP_NAME   = "app_name" //name change
    VERSION    = "1.0.${BUILD_NUMBER}" //automatic buildNumber
    DEV_PORT   = "3000"
    PROD_PORT  = "8080"
  }

  stages {
    stage('Checkout') {
      steps {
        git branch: 'dev',
            url: 'https://bitbucket.org/org/repo.git'
            or
            url: 'https://github.com/userId/repoName'
      }
    }

    stage('Build Docker Image') {
      steps {
        sh """
          docker build -t $APP_NAME:$VERSION .
        """
      }
    }

    stage('Deploy DEV') {
      steps {
        sh """
          docker rm -f $APP_NAME-dev || true
          docker run -d \
            --name $APP_NAME-dev \
            --restart unless-stopped \
            -p $DEV_PORT:80 \
            $APP_NAME:$VERSION
        """
      }
    }

(OR)

    stage('Deploy PROD') {
      steps {
        sh """
          docker rm -f $APP_NAME-prod || true
          docker run -d \
            --name $APP_NAME-prod \
            --restart unless-stopped \
            -p $PROD_PORT:80 \
            $APP_NAME:$VERSION
        """
      }
    }
  }

  post {
    failure {
      echo "Deployment failed. PROD not modified unless explicitly deployed."
    }
  }
}

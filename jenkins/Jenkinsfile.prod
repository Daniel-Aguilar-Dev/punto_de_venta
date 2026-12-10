pipeline {
	agent any

	environment {
		COMPOSE_PROJECT_NAME = 'abarrotes_prod'
		COMPOSE_FILE = 'docker-compose.yml'
		ENV_FILE = credentials('abarrotes-env-prod')
	}

	stages {
		stage('Parar servicios') {
			steps {
				echo 'Deteniendo contenedores de produccion...'
				sh '''
					docker compose -p ${COMPOSE_PROJECT_NAME} -f ${COMPOSE_FILE} --env-file ${ENV_FILE} down
				'''
			}
		}
		stage('Eliminar imagenes') {
			steps {
				echo 'Eliminando imagenes antiguas de produccion...'
				sh '''
					IMAGENES=$(docker compose -p ${COMPOSE_PROJECT_NAME} -f ${COMPOSE_FILE} --env-file ${ENV_FILE} config --images | sort -u)
					for IMAGE in $IMAGENES; do
						echo "Eliminando imagen: $IMAGE"
						docker rmi "$IMAGE" || true
					done
				'''
			}
		}
		stage('Construir imagenes') {
			steps {
				echo 'Creando nuevas imagenes de produccion...'
				sh '''
					docker compose -p ${COMPOSE_PROJECT_NAME} -f ${COMPOSE_FILE} --env-file ${ENV_FILE} build --no-cache
				'''
			}
		}
		stage('Levantar servicios') {
			steps {
				echo 'Levantando contenedores de produccion...'
				sh '''
					docker compose -p ${COMPOSE_PROJECT_NAME} -f ${COMPOSE_FILE} --env-file ${ENV_FILE} up -d
				'''
			}
		}
	}

	post {
		success {
			echo 'Ejecucion del pipeline de produccion finalizada.'
		}
		failure {
			echo 'Error en el pipeline de produccion. Revisa los logs de ejecucion.'
		}
	}
}

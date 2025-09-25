FROM postgres:17.6-alpine3.22
WORKDIR .
ADD ./init.sql ./docker-entrypoint-initdb.d
RUN chmod a+r ./docker-entrypoint-initdb.d/*
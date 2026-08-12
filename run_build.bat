@echo off
set "JAVA_HOME=C:\Users\Usuario\.jdks\corretto-17.0.3"
set "PATH=%JAVA_HOME%\bin;%PATH%"
cd /d C:\Users\Usuario\IdeaProjects\plataforma_eventos_ingressos
set "MVN=C:\Users\Usuario\.m2\wrapper\dists\apache-maven-3.9.16\0daed3be3ebd1c706f0e69e8b07c6b73f5cc4ea3dfce72a8d0ec2e849ca2ddb0\bin\mvn.cmd"
call "%MVN%" %* > build.log 2>&1

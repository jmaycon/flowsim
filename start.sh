#!/bin/bash

# start.sh
# Automates launching all Flowsim microservices and the React UI in parallel.

# Trap EXIT signal to automatically kill all background processes started by this script when it exits (e.g. via Ctrl+C)
trap "echo -e '\nStopping all services...'; kill 0" EXIT

# Function to wait for a port to be listening
wait_port() {
  local name=$1
  local port=$2
  echo "Waiting for $name to start on port $port..."
  while ! (echo > /dev/tcp/127.0.0.1/$port) >/dev/null 2>&1; do
    sleep 1
  done
  echo "  [+] $name is ready!"
}

echo "========================================================="
echo "         Flowsim Services Startup Orchestrator           "
echo "========================================================="
echo "Compiling Spring Boot project..."
mvn compile
if [ $? -ne 0 ]; then
  echo "Compilation failed! Aborting startup."
  exit 1
fi
echo "Compilation successful!"
echo "========================================================="

echo "Starting all services concurrently in the background..."

# 1. Investigator (Port 30011)
mvn spring-boot:run "-Dspring-boot.run.main-class=agents.agents.investigator.InvestigatorAgent" "-Dspring-boot.run.arguments=--spring.profiles.active=investigator" > investigator.log 2>&1 &

# 2. Museum Staff (Port 30012)
mvn spring-boot:run "-Dspring-boot.run.main-class=agents.agents.museum.staff.MuseumStaffAgent" "-Dspring-boot.run.arguments=--spring.profiles.active=museum-staff" > museum.log 2>&1 &

# 3. Security Guard (Port 30013)
mvn spring-boot:run "-Dspring-boot.run.main-class=agents.agents.security.SecuritySystemAgent" "-Dspring-boot.run.arguments=--spring.profiles.active=security" > security.log 2>&1 &

# 4. Detective (Port 30010)
mvn spring-boot:run "-Dspring-boot.run.main-class=agents.agents.detective.DetectiveAgent" "-Dspring-boot.run.arguments=--spring.profiles.active=detective" > detective.log 2>&1 &

# 5. Orchestrator (Port 8080)
mvn spring-boot:run "-Dspring-boot.run.main-class=agents.orchestrator.OrchestratorApplication" "-Dspring-boot.run.arguments=--spring.profiles.active=orchestrator" > orchestrator.log 2>&1 &

# 6. Flow Simulator UI (Port 3000)
npm start --prefix ui > ui.log 2>&1 &

echo "========================================================="
# Wait for all services to be up and running
wait_port "Investigator" 30011
wait_port "Museum Staff" 30012
wait_port "Security Guard" 30013
wait_port "Detective" 30010
wait_port "Orchestrator" 8080
wait_port "Flow Simulator UI" 3000

echo "========================================================="
echo -e "\033[0;32mAll services and UI started successfully!\033[0m"
echo "---------------------------------------------------------"
echo -e "   Orchestrator Dashboard URL:  \033[0;36mhttp://localhost:8080\033[0m"
echo -e "   Flow Simulator UI URL:       \033[0;36mhttp://localhost:3000\033[0m"
echo "---------------------------------------------------------"
echo "Logs are written to: *.log"
echo "Press Ctrl+C to stop all services."

# Wait indefinitely for signal
while true; do
  sleep 1
done

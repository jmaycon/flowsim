#!/bin/bash

# start.sh
# Automates launching Flowsim services with interactive startup options.

# Trap EXIT signal to automatically kill all background processes started by this script when it exits (e.g. via Ctrl+C)
echo "Cleaning existing log files..."
rm -f *.log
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

# Service start helpers
start_detective() {
  echo "Starting Detective (Port 30010)..."
  mvn spring-boot:run "-Dspring-boot.run.main-class=agents.agents.detective.DetectiveAgent" "-Dspring-boot.run.arguments=--spring.profiles.active=detective" > detective.log 2>&1 &
}

start_investigator() {
  echo "Starting Investigator (Port 30011)..."
  mvn spring-boot:run "-Dspring-boot.run.main-class=agents.agents.investigator.InvestigatorAgent" "-Dspring-boot.run.arguments=--spring.profiles.active=investigator" > investigator.log 2>&1 &
}

start_museum_staff() {
  echo "Starting Museum Staff (Port 30012)..."
  mvn spring-boot:run "-Dspring-boot.run.main-class=agents.agents.museum.staff.MuseumStaffAgent" "-Dspring-boot.run.arguments=--spring.profiles.active=museum-staff" > museum.log 2>&1 &
}

start_security() {
  echo "Starting Security Guard (Port 30013)..."
  mvn spring-boot:run "-Dspring-boot.run.main-class=agents.agents.security.SecuritySystemAgent" "-Dspring-boot.run.arguments=--spring.profiles.active=security" > security.log 2>&1 &
}

start_orchestrator() {
  echo "Starting Orchestrator (Port 8080)..."
  mvn spring-boot:run "-Dspring-boot.run.main-class=agents.orchestrator.OrchestratorApplication" "-Dspring-boot.run.arguments=--spring.profiles.active=orchestrator" > orchestrator.log 2>&1 &
}

start_ui() {
  echo "Starting Flow Simulator UI (Port 3000)..."
  npm start --prefix ui > ui.log 2>&1 &
}

# Track started services
started_detective=0
started_investigator=0
started_museum_staff=0
started_security=0
started_orchestrator=0
started_ui=0
requires_compilation=0

echo "========================================================="
echo "         Flowsim Services Startup Orchestrator           "
echo "========================================================="
echo "Choose services to start:"
echo "1) Flowsim react UI only"
echo "2) mcp + flow sim uiagents"
echo "3) all"
echo "4) Exit"
echo "---------------------------------------------------------"
read -p "Select option(s) [1-4, separated by commas]: " options
echo "========================================================="

# Split options by comma
IFS=',' read -ra ADDR <<< "$options"
for opt in "${ADDR[@]}"; do
  # Remove leading/trailing spaces
  opt=$(echo "$opt" | xargs)
  case $opt in
    1)
      started_ui=1
      ;;
    2)
      started_ui=1
      started_investigator=1
      started_museum_staff=1
      started_security=1
      started_detective=1
      requires_compilation=1
      ;;
    3)
      started_ui=1
      started_investigator=1
      started_museum_staff=1
      started_security=1
      started_detective=1
      started_orchestrator=1
      requires_compilation=1
      ;;
    4)
      echo "Exiting."
      exit 0
      ;;
    *)
      echo "Warning: Unknown option '$opt' skipped."
      ;;
  esac
done

# If no services were selected, exit
if [ $started_detective -eq 0 ] && [ $started_investigator -eq 0 ] && [ $started_museum_staff -eq 0 ] && [ $started_security -eq 0 ] && [ $started_orchestrator -eq 0 ] && [ $started_ui -eq 0 ]; then
  echo "No services selected. Exiting."
  exit 0
fi

# 1. Compile Java project if needed
if [ $requires_compilation -eq 1 ]; then
  echo "Compiling Spring Boot project..."
  mvn compile
  if [ $? -ne 0 ]; then
    echo "Compilation failed! Aborting startup."
    exit 1
  fi
  echo "Compilation successful!"
  echo "========================================================="
fi

# 2. Start selected Java services concurrently
[ $started_investigator -eq 1 ] && start_investigator
[ $started_museum_staff -eq 1 ] && start_museum_staff
[ $started_security -eq 1 ] && start_security
[ $started_detective -eq 1 ] && start_detective
[ $started_orchestrator -eq 1 ] && start_orchestrator

# 3. Start React UI last (if selected)
if [ $started_ui -eq 1 ]; then
  start_ui
fi

echo "========================================================="
# Wait for the started services to be up and running
[ $started_detective -eq 1 ] && wait_port "Detective" 30010
[ $started_investigator -eq 1 ] && wait_port "Investigator" 30011
[ $started_museum_staff -eq 1 ] && wait_port "Museum Staff" 30012
[ $started_security -eq 1 ] && wait_port "Security Guard" 30013
[ $started_orchestrator -eq 1 ] && wait_port "Orchestrator" 8080
[ $started_ui -eq 1 ]           && wait_port "Flow Simulator UI" 3000

echo "========================================================="
echo -e "\033[0;32mSelected services started successfully!\033[0m"
echo "---------------------------------------------------------"
[ $started_orchestrator -eq 1 ] && echo -e "   Orchestrator Dashboard URL:  \033[0;36mhttp://localhost:8080\033[0m"
[ $started_ui -eq 1 ]           && echo -e "   Flow Simulator UI URL:       \033[0;36mhttp://localhost:3000\033[0m"
echo "---------------------------------------------------------"
echo "Logs are written to: *.log"
echo "Press Ctrl+C to stop all running services."

# Wait indefinitely for signal
while true; do
  sleep 1
done

#!/bin/bash

#
# Copyright 2025 The Android Open Source Project
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#

# Script to run Gradle Profiler for multiple scenarios
# Each scenario outputs to a separate directory

set -e

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}Starting Gradle Profiler benchmark runs...${NC}"

# Create output directory if it doesn't exist
mkdir -p ~/StudioProjects/nowinandroid/profile-out

# Run ABI Change scenario
echo -e "\n${GREEN}Running ABI Change scenario...${NC}"
gradle-profiler --benchmark --scenario-file abi_change.scenario \
  --project-dir ~/StudioProjects/nowinandroid \
  --gradle-user-home ~/.gradle \
  --output-dir ~/StudioProjects/nowinandroid/profile-out/abi_change

# Run Non-ABI Change scenario
echo -e "\n${GREEN}Running Non-ABI Change scenario...${NC}"
gradle-profiler --benchmark --scenario-file non_abi_change.scenario \
  --project-dir ~/StudioProjects/nowinandroid \
  --gradle-user-home ~/.gradle \
  --output-dir ~/StudioProjects/nowinandroid/profile-out/non_abi_change

# Run Cold Build scenario
echo -e "\n${GREEN}Running Cold Build scenario...${NC}"
gradle-profiler --benchmark --scenario-file cold_build.scenario \
  --project-dir ~/StudioProjects/nowinandroid \
  --gradle-user-home ~/.gradle \
  --output-dir ~/StudioProjects/nowinandroid/profile-out/cold_build

echo -e "\n${BLUE}All benchmark runs completed!${NC}"
echo -e "Results are available in the following directories:"
echo -e "  - ~/StudioProjects/nowinandroid/profile-out/abi_change"
echo -e "  - ~/StudioProjects/nowinandroid/profile-out/non_abi_change"
echo -e "  - ~/StudioProjects/nowinandroid/profile-out/cold_build"

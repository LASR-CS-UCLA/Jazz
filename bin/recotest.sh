#!/bin/bash

# Usage: recotest.sh RESOURCE
# Eg:
#    recotest.sh reco
#

java -classpath ../build Jazz.PersonalClusters.RecoTester.Test $@



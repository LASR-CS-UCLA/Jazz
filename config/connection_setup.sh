#!/bin/sh
#copy to $Home/.jazz-$hostname directory
sudo pand --listen --master --role=NAP
sleep 15
sudo ifconfig bnep0 10.0.0.1 netmask 255.255.255.0 broadcast 10.0.0.255
sudo route add -host 10.0.0.2 dev bnep0

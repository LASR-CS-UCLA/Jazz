
NAME=`hostname -s`

PDIR=${HOME}/.jazz-${NAME}


install: ${PDIR}
	cp -u *.properties ${PDIR}

clean:
	cd ${PDIR} && rm *.properties

${PDIR}:
	mkdir -p ${PDIR}





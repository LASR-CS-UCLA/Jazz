SUBDIRS = `find . -type d ! -name "." ! -name "CVS" -print -prune`

JAZZ_DIRS = Gnutella Gift NetShareDaemon 

all:jazz  
	javac -g *.java

jazz:
	for i in $(JAZZ_DIRS) ; do cd $$i ; $(MAKE) ; cd .. ; done

tags:
	for i in $(SUBDIRS) ; do cd $$i ; $(MAKE) $@ ; cd .. ; done
	find . -name CVS -prune -o -name "*.java" -print | etags -

clean:
	for i in $(SUBDIRS) ; do cd $$i ; $(MAKE) $@ ; cd .. ; done
	rm -f TAGS *.class
	rm -f *.log *.log~ 

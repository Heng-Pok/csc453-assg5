JAVAC = javac
SRC = aux/*.java sym/*.java lexer/*.java ast/*.java parser/*.java sem/*.java

all: compile luca_sem

compile:
	$(JAVAC) $(SRC)

luca_sem:
	@printf '#!/bin/bash\njava -cp . sem.Semantics "$$@"\n' > luca_sem
	@chmod +x luca_sem

clean:
	rm -f */*.class luca_sem

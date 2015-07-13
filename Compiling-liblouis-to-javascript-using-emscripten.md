# Compiling liblouis to javascript using emscripten

[LibLouis](http://liblouis.org)

> The Liblouis software suite provides an open-source braille translator, back-translator and formatter for a large number of languages and braille codes. It is a set of libraries designed for use in any of a number of applications, both free and commercial. It is written in C so that it does not require a runtime environment and hence can be used in applications written in high-level languages such as Java and Python.

[Emscripten](https://kripken.github.io/emscripten-site/)

> Emscripten is an LLVM-based project that compiles C and C++ into highly-optimizable JavaScript in asm.js format. This lets you run C and C++ on the web at near-native speed, without plugins. 

This document is a step-by-step description of liblouis compilation and use with emscripten. We will first install emscripten and its dependencies, then compile liblouis using emscripten and finally call liblouis inside a browser. Note that some instructions are specific to Debian Jessie. 

## Install emscripten dependencies (debian packages)

	apt-get install build-essential
	apt-get install cmake
	apt-get install git
	apt-get install nodejs

## Install emscripten

	# Get emscripten sdk (emsdk)
	wget https://s3.amazonaws.com/mozilla-games/emscripten/releases/emsdk-portable.tar.gz
	tar xzf emsdk-portable.tar.gz
	cd emsdk_portable
	# Fetch the latest registry of available tools.
	./emsdk update
	# Download and install the latest SDK tools.
	./emsdk install latest

This last step might take some time as we are compiling the compilation toolchain.

> If you get the following error while "emsdk install latest" (should be fixed soon): 
>
>		"Manifest error: No tool by name 'clang-tag-1.34.1-64bit' found!
>        his may indicate an internal SDK error!"
>
> Then edit emsdk_manifest.json, change the line 1093 
>
>		"uses": ["clang-tag-%tag%-64bit", "emscripten-tag-%tag%-64bit"],
>
> to
>
>		"uses": ["clang-tag-e%tag%-64bit", "emscripten-tag-%tag%-64bit"], 
>
> then rerun 
>
>		./emsdk install latest
> 
> The error should be gone.

Then create/override a ~/.emscripten file using ./emsdk activate latest

	# Make the "latest" SDK "active"
	./emsdk activate latest

We need to modify the incorrect path of the (debian) nodejs executable in this ~/.emscripten from

	NODE_JS = 'node'

to

	NODE_JS = '/usr/bin/nodejs'

We now can set the current Emscripten path by sourcing emsdk_env.sh (must be done prior to using the compile chain tools emmake and emconfigure) with :

	# set emscripten environement variables
	source ./emsdk_env.sh

We are now ready to compile anything C to javascript.

Note : see [emscripten documentation section "Getting started"](https://kripken.github.io/emscripten-site/docs/getting_started/downloads.html) for more information

## Get and compile Liblouis

### Get liblouis sources

Compilation with emscripten should not be done in the same directory you use to compile to native binary as objects are incompatibles.

	# get out of emscripten directory if not already done
	cd ..
	wget https://github.com/liblouis/liblouis/releases/download/v2.6.3/liblouis-2.6.3.tar.gz
	tar xzf liblouis-2.6.3.tar.gz
	cd liblouis-2.6.3

###  Compile liblouis with emscripten

Don't forget to load emscripten env variables by sourcing emsdk_env.sh

    source /the/path/to/emsdk_portable/emsdk_env.sh

Launch ./configure script from emconfigure using the emscripten "master" (installation) directory as prefix. (This prefix is for liblouis installation in emscripten environement. It will be usefull later  to link liblouistdml to liblouis.)

    emconfigure ./configure --prefix=/the/path/to/emsdk_portable/emscripten/master

Then make with emmake

	emmake make

Libouis should now be compiled. Now we need to "link" the compiled objects into a javascript file. This is done using the "emcc" command. 

	emcc liblouis/.libs/liblouis.so.2.6.0 gnulib/*.o 

We are done : a javascript "a.out.js" file should be generated.

Note : see [emscripten documentation section "Building projects"](https://kripken.github.io/emscripten-site/docs/compiling/Building-Projects.html) for more informations.

## Javascript bindings

We want to define a proper liblouis javascript interface encapsulating C-style generated function in order to hide memory allocation details and javascript/C type construction for exported functions. This can be done by providing emcc a binding file for exported symbols. 

Let's take the simple exemple of `lou_version`. Lou_version returns the version string and has no input parameter. The same will apply to other, and more complicated (with memory allocation/free) lou_xxx exported functions.

`Lou_version` can be exported by adding the following to the emcc command

	-s EXPORTED_FUNCTIONS="['_lou_version']"

We create a javascript binding for lou_version in our binding file called liblouis.js 

	mkdir -p javascript/src
	echo '
		function libLouis(){
			this.version  = Module.cwrap("lou_version","string");
			return this;
		}
	' > javascript/src/liblouis.js

We now add our binding to the emcc target by adding the following to the emcc command

	emcc ... \
		--post-js javascript/src/liblouis.js \
		...

This time, we will generate a web page including the javascript version of liblouis  using :

	emcc ... \
	     -o javascript/build/lou_version.html \
		...

Note that javascript/build/ directory must exist, so :
	
	mkdir -p javascript/build

Complete emcc "link" command line is as follows :

	emcc liblouis/.libs/liblouis.so.2.6.0 gnulib/*.o \
	     -o javascript/build/lou_version.html \
	     -s EXPORTED_FUNCTIONS="['_lou_version','_lou_charSize']" \
	     --post-js javascript/src/liblouis.js \

Note : `lou_charSize` is included because lou_version needs it ; if `lou_charSize` was not exported we would get a javascript error : "Assertion failed: Cannot call unknown function lou_charSize (perhaps LLVM optimizations or closure removed it?) lou_translate.html:1245." 

We can now load the generated html+js page in a browser :

	iceweasel javascript/build/lou_version.html

In the developer console, type : 

	libLouis().version();

Console should display the version string :

	"2.6.3"

Note : see [emscripten documentation section "Interacting with code"](https://kripken.github.io/emscripten-site/docs/porting/connecting_cpp_and_javascript/Interacting-with-code.html) for more information


## Tables 

If we need to use liblouis from a browser (as opposed to nodejs), we will be unable to fetch liblouis translation tables from the local hard drive disk. Such a case is covered by emcc "--preload-file" option 

The "--preload-file" packages the transcription tables found in "tables" directory in a data file accessible from javascript. For now, we add all tables to our javascript "binary". (See similar option "--embed-file"). 

	emcc ... \
    	--preload-file tables \
		...

Note : see [emscripten documentation section "Packaging files"](https://kripken.github.io/emscripten-site/docs/porting/files/packaging_files.html#packaging-files) for more information

## Summary 

Our final emcc command line for liblouis inclusion in a web page is :

	emcc liblouis/.libs/liblouis.so.2.6.0 gnulib/*.o \
		-o javascript/build/liblouis.html \
		--preload-file tables \
     	--post-js javascript/src/liblouis.js \		
	    -s EXPORTED_FUNCTIONS="['_lou_getProgramPath','_lou_version','_lou_charSize','_lou_translateString','_lou_translate','_lou_translatePrehyphenated','_lou_hyphenate','_lou_dotsToChar','_lou_charToDots','_lou_backTranslateString','_lou_backTranslate','_lou_logPrint','_lou_logFile','_lou_readCharFromFile','_lou_logEnd','_lou_getTable','_lou_registerTableResolver','_lou_compileString','_lou_setDataPath','_lou_getDataPath','_lou_registerLogCallback','_lou_setLogLevel','_lou_indexTables','_lou_findTable','_lou_free']" 
	    

This will generate a web page (javascript/build/liblouis.html) containing the liblouis javascript code, with a link to table data, and will expose the liblouis.js api.

## A quick liblouis transcription in the browser

In order to quickly see a transcription result in the browser without binding every lou_xxx to javascript, lets add a short C function to lou_translateString.c with string preparation (extParseChars) and presentation (showString), as well as the allocation work.

	#define WE_KNOW_THE_SIZE_OF_UNKNOWN_STRINGS 2048

	char* translate_quirky(const char* tableList, const char* text){

		 widechar inbuf[WE_KNOW_THE_SIZE_OF_UNKNOWN_STRINGS];
		 widechar outbuf[WE_KNOW_THE_SIZE_OF_UNKNOWN_STRINGS];
		 int outlen = WE_KNOW_THE_SIZE_OF_UNKNOWN_STRINGS; 
		 int inlen = extParseChars (text, inbuf);
		 int success =  lou_translate (tableList, inbuf, &inlen, outbuf, &outlen, NULL,
			      NULL, NULL, NULL, NULL, 0);
		 // success is not checked !
         return showString(outbuf,outlen);
	}

Let's add a binding in javascript/src/liblouis.js

	function libLouis(){
			this.version  = Module.cwrap("lou_version","string");			
			...			
			this.translate_quirky = Module.cwrap("translate_quirky",'string',
																	['string','string']);
		    ...
	}

We now add our function to the emcc exported functions list

	emcc \
		... \
		-s EXPORTED_FUNCTIONS="[ ...,'_translate_quirky', ... ]" \
        ...

Then make (emmake make), link (emcc ...) and load the generated html file in iceweasel :

	iceweasel javascript/build/liblouis.html
	
Finaly open the developer console and type :

	libLouis().translate_quirky("tables/en-us-g2.ctb","Hello, World!");

which outputs in the console : 

	"',hello1 ,_w6'"

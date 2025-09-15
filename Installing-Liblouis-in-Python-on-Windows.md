# Installing Liblouis in Python on Windows

These steps are a temporary solution while the liblouis python package is being updated on PyPI - see [Issue #1700](https://github.com/liblouis/liblouis/issues/1700).

Tested with Python 3.13 and liblouis 3.35.0 on Windows 11.

1. Download and extract the latest liblouis Windows build from link on this page https://liblouis.io/downloads/.

    Choose the one ending ```win32.zip```  or ```win64.zip``` depending on whether you are installing for 32 bit or 64 bit Python. 

1. Note the full path to ```liblouis.dll``` file in the bin directory of this.
1. Download and extract the latest liblouis source code from same page (https://liblouis.io/downloads/).
1. Find the python directory within this.
1. Create a file here called ```pyproject.toml``` with minimal contents:

    ```
    [build-system]
    requires = ["setuptools", "wheel"]
    build-backend = "setuptools.build_meta"
    ```

    (this is a new step necessary since the removal of ```distutils``` module from Python 3.12+)

1. Navigate to louis directory within the python directory of liblouis source code.
1. Find the ```__init__.py.in``` file within this and open in a text editor.
1. Find and edit the following string:

    ```"###LIBLOUIS_SONAME###"```

    to the full path of the ```liblouis.dll``` file on your computer noted above.

    e.g. ```"C:\\user\\[name]\\liblouis-win64\\bin\\liblouis.dll"```

    (you need to use double backslashes or single forward slashes)

1. Save this file as ```__init__.py``` (removing ".in" extension)
1. Open a Command Prompt in the liblouis source code python directory and run this command:

    ```pip install .```

    This instructs pip to look for a ```pyproject.toml``` in the current directory and use the build system defined therein.
   
    The liblouis python module called ```louis``` should now be installed in your Python and can be used in a python script as follows:

    ```
    import louis

    print(louis.version())
    print(louis.translateString(["unicode.dis", "en-ueb-g2.ctb"], "Hello World!"))
    ```

    The output should be something like:

    ```
    3.35.0
    ⠠⠓⠑⠇⠇⠕⠀⠠⠸⠺⠖
    ```

    NOTE: In order for louis to find the braille tables you either need to set a Windows Environment Variable called ```LOUIS_TABLEPATH``` to the path of the folder where liblouis tables are located on your computer or you need to use the full path to the first table in the list of tables given as the first argument in call to function: louis.translateString()




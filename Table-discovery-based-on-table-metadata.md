## Documentation about metadata format and search API

Metadata format: http://liblouis.org/documentation/liblouis.html#Table-Metadata

API:
- [`lou_findTable`](http://liblouis.org/documentation/liblouis.html#lou_005ffindTable)
- [`lou_indexTables`](http://liblouis.org/documentation/liblouis.html#lou_005findexTables)
- `lou_getTableInfo`

## Standard metadata tags

There is no official standard for the tags yet. The idea is to start using something and adapt if needed. More real use is needed to know the full requirements. Below is a tentative list of possible tags and their meaning. It's the tags that are currently being used in tables. Note that the same tag may appear multiple times in a table (with different values).

- `#+locale` (*deprecated*): The locale the braille code applies to. Must be a [RFC 5646](https://tools.ietf.org/html/rfc5646) language tag. In short this means:
  - two-letter language subtag (ISO 639-1) or three-letter tag ([ISO 639-2](https://www.loc.gov/standards/iso639-2/php/code_list.php), [ISO 639-3](https://en.wiktionary.org/wiki/Appendix:ISO_639-3_codes/Others) or [ISO 639-5](https://en.wikipedia.org/wiki/List_of_ISO_639-5_codes)) if no two-letter tag exists (see [list of tags](http://www.iana.org/assignments/language-subtag-registry/language-subtag-registry))
  - zero or more additional subtags separated with '-'
  
  A region subtag ([ISO 3166-1 alpha-2](https://en.wikipedia.org/wiki/ISO_3166-1_alpha-2)) should only be specified if the braille code is specific to that region and a distinction must be made with other regions. A script subtag refers to the input script (the output script is assumed to be "Brai") and should only be specified if the language can be written in different scripts and the table does not support all of them.

  `#+locale` is a shorthand for `#+language` and `#+region`. It is preferred to use those tags instead.

- `#+language`: The primary target language of braille code, the language for which the table is designed. Must be a [RFC 5646](https://tools.ietf.org/html/rfc5646) language tag. A region subtag should only be specified if needed to identify the language itself (which is very unlikely). Use the `#+region` tag to specify the region where the braille code applies.

- `#+region`: The region or community in which the braille code applies. Must be a [RFC 5646](https://tools.ietf.org/html/rfc5646) language tag. This means a mandatory language subtag and an optional region subtag. In other words, the region is expressed as a "language community" rather than a geographical location. If this tag is not specified it is assumed to be equal to `#+language` (primary target language).

- `#+type`: Type of braille code. Possible values are
  - `literary` for regular text
  - `computer` for computer braille (one-to-one mapping from braille symbol to print symbol)
  - `math` for mathematical expressions
- `#+contraction`: Contraction grade, according to a universal meaning. Possible values are
  - `no`
  - `partial`
  - `full`

  Only relevant for type `literary`.
- `#+grade`: Contraction grade, according to the local meaning, as a number. For example, for English braille `0` means computer braille and `1` means (literary) uncontracted, `1.5` means partially contracted and `2` is fully contracted. But for German braille `0` means (literary) uncontracted, `1` is partially contracted and `2` is fully contracted.
- `#+dots`: `6` or `8`.
- `#+direction`: Whether the table is suited for forward or backward translation or both.
  - `forward`
  - `backward`
  - `both`
- `#+system`: Identifier of the implemented braille system as a whole (not identifying specific variants like g1/g2; this info should be encoded in other fields). Ideally this identifier should be in some official braille metadata registry. This could possibly be linked to [DAISY standardisation work](https://github.com/daisy/epub-revision-a11y/wiki/Proposed-approach-for-Braille-metadata).
- `#+variant`: Variant of the braille system, but not related to contraction grade (e.g. currently used in cmn-Hans-CN table to specify that the code does not convey tone information).
- `#+version`: Publication year of the braille code.
- `#+unicode-range`: whether the characters used in this table all fall inside the 0-U+FFFF Unicode range (`ucs2`), or whether some characters are in the U+10000-U+10FFFF range (`ucs4`). This metadata field exists because the latter category of tables will not work with versions of Liblouis compiled for 16-bit.

Other ideas are:

- `#+id`: Globally unique identifier (guid) of the Liblouis table (see https://github.com/liblouis/liblouis/issues/285).
- `#+authority`: The braille authority that maintains the braille code. Closely related to `#+system`.

These are deprecated:

- ~~`#+hyphenation`: Whether or not the table includes a hyphenation table. `yes` or `no`.~~ (see https://github.com/liblouis/liblouis/issues/334)

Note that various other metadata can be thought of, but is not necessarily suited for discovery. For example:

- `#-name`: Pretty name/descriptions of braille code/table (endonym)
- `#-display-name`: Localized names/descriptions of braille code/table (exonym)
- `#-index-name`: For selecting a table from a list fast and efficiently we need the most important information only without any redundant information. Also It should look nice when sorted. This in contrast to the existing `#-display-name` field which is for describing a table accurately and should sound good.
- `#-maintainer`: Current maintainer(s) of the table. This is the person that should be contacted when changes to the table are proposed or when there is a question about the table. The name of the person can be followed by the contact information (email or URL) within angle brackets. Multiple `#-maintainer` fields are allowed.
- `#-author`: All people that have contributed to the table. Multiple fields are allowed. Contact information may be included within angle brackets.
- `#-license`
- `#-copyright`
- `#-updated`: Date when table was last updated.
- Link to official documentation about the braille code

## See also

- https://github.com/liblouis/liblouis/pull/41
- https://github.com/liblouis/liblouis/pull/195

## History

The following was extracted from the old wiki. Note that there is a difference between the design described here and what is actually implemented at the moment.

### 6 Aug 2014

Bert said:

> We need to finally develop a header format that can contain metadata
> about the table, and an API that can extract this metadata and query
> tables. The most common need is to have pretty table names in GUI's.
> 
> There have been numerous discussions about this in the past, and
> Greg Kearney has brought it up again lately:
> 
> - [Translatable table names in Liblouis...](http://www.freelists.org/post/liblouis-liblouisxml/Translatable-table-names-in-Liblouis-independent-with-screen-readers-now-used-methods-possible-doing-this) (22 May 2012)
> - [Grouping tables according to language and Braille code](http://www.freelists.org/post/liblouis-liblouisxml/Grouping-tables-according-to-language-and-Braille-code) (23 July 2012)
> - [List of Braille tables (standalone)](http://www.freelists.org/post/liblouis-liblouisxml/List-of-Braille-tables-standalone,15) (21 March 2013)
> - [Table of human readable tables](http://www.freelists.org/post/liblouis-liblouisxml/Table-of-human-readable-tables) (3 June 2014)
> 
> (add more links if you find them!)
> 
> I don't think that the once suggested alternative of encoding the
> metadata in file names is an option anymore, the main support comes
> for the table header idea.
> 
> Greg's proposal is not bad:
> 
>     #afr#1#Afrikaans Uncontracted#za#Afrikaans ongekontrakteerde
> 
> but for me this format is not flexible/extensible enough. I'd like to
> see for example some kind of list of key-value pairs where some
> keys/values are standardized and other can be freely chosen.


### 20 Oct 2014

Bert said:

> Related: https://github.com/liblouis/liblouis/blob/website/doc/todo/translatable_table_names.mdwn

and:

> For my DAISY Pipeline 2 work I have been nurturing the idea of selecting translators
> based on some kind of "translator query". The syntax I am proposing is inspired by
> CSS media queries. A query is basically a list of key-value pairs or keywords.
> 
> Let's take Greg's example:
> 
>     #afr#1#Afrikaans Uncontracted#za#Afrikaans ongekontrakteerde
> 
> It consists of 5 metadata fields. 3 of them can be used for automatic table selection.
> Combining the two locale fields (language and country) into a single tag, the
> corresponding query would look like this:
> 
>     (locale:af-ZA) (grade:1)
> 
> The same key-value pairs could be put in liblouis table headers. I like the idea of
> having the metadata in special comments, in order to assure backwards compatibility
> of new tables with old library versions, and so that implementations of the liblouis
> table format can choose whether or not they support metadata.
> 
> A possible syntax could be `#+<KEY>: <value>`
> 
>     #+LOCALE: af-ZA
>     #+GRADE: 1
>     #+PRETTY_NAME: Afrikaans ongekontrakteerde
>     #+PRETTY_NAME_EN: Afrikaans Uncontracted
> 
> (This is org-mode's syntax.) The keywords would be case-insensitive. Some keywords
> will be standard, such as LOCALE, GRADE and PRETTY_NAME, but I wouldn't restrict
> the allowed keywords in any way, in order to keep the system flexible.
> 
> The CSS query syntax also allows single keywords, without a value. For example:
> 
>     (ueb) (grade:2)
> 
> This could be reflected in a `#+TAGS` field with a list of space-separated "tags":
>     
>     #+LOCALE: en-US
>     #+GRADE: 2
>     #+TAGS: ueb
> 
> See also follow-up discussion [Liblouis table header](https://www.freelists.org/post/liblouis-liblouisxml/Liblouis-table-header).


### 2 May 2015

Bert said:

> Design Proposal
> ===============
> 
> I've tried to make the initial design as simple and elegant as
> possible, with little special handling. More advanced stuff can
> be added later. The system only deals with the problem of table
> discovery, NOT with the problem of localization. 
> 
> Table metadata must be added in the form of key-value fields in
> comment lines at the top of the table. A metadata field can also be a
> single keyword without a colon and value (this syntax was chosen in
> favor of the special TAGS field in order to keep things simple). A
> keyword without a value is shorthand for keyword:yes.
> 
>     #+FOO: value
>     #+BAR: value
>     #+BAZ
> 
> Before tables can be queried, all the table files are analyzed and
> indexed by liblouis. Only tables with metadata in the header will be
> considered during a query.
> 
> A table query is a list of key-value pairs or keywords without a
> value, separated by spaces. Keys and values are joined by a colon and
> no spaces.
> 
>     FOO:value BAZ
> 
> 
> The API
> -------
> 
>     void lou_indexTables(char * tablePath);
> 
> Parses, analyzes and indexes all tables on tablePath. tablePath is a
> colon-separated list of directories to search for tables. This
> function must be called prior to lou_findTable(). Warning/error
> messages are given when tables contain invalid or duplicate metadata
> fields.
> 
>     char * lou_findTable(char * query);
> 
> Finds the best match for a table query. Returns a string with the
> table name. Returns NULL if no match can be found. Warning/error
> messages are given when the query is invalid.
> 
> 
> The match algorithm
> -------------------
> 
> 1. Validation
> 
>    Invalid fields are discarded. When a table or a query contains more
>    than one field with the same key (after normalization, see #2), all
>    except the first are ignored.
> 
> 2. Normalization
> 
>    Fields in table headers and queries are normalized. Keys and values
>    are converted to lowercase, underscores are replaced with
>    hyphens. Keywords without a value are given the value "yes". From
>    then on, they are treated as any other field. Fields with key
>    "locale" are replaced with 1, 2 or 3 other fields, depending on the
>    value. A "language" field if the locale value has a language part,
>    a "country" field if the locale value has a country part, and a
>    "variant" field if the locale value has a variant part. From then
>    on, "language", "country" and "variant" fields are treated as any
>    other field.
> 
> 3. Match computation
> 
>    The query is matched against each table, and for each table a match
>    quotient is computed. The table with the highest match quotient is
>    selected. How a feature contributes to the match quotient depends
>    on its importance, on whether the feature is undefined, defined
>    with the same value (positive match), or defined with a different
>    value (negative match), and on the mode. Features defined first in
>    a query have higher importance, and features marked with a "!"
>    have ultimate importance. In "fuzzy" mode, negative matches and
>    undefined features get a lower penalty.

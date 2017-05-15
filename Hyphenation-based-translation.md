<!-- markdown-toc start - Don't edit this section. Run M-x markdown-toc-generate-toc again -->
**Table of Contents**

- [Introduction](#introduction)
- [Status](#status)
- [History](#history)

<!-- markdown-toc end -->

# Introduction

The core idea is that you can use hyphenation points to determine
whether a translation rule (in particular the `nocross` rule) will be
applied or not. This will give you a more flexible and natural
approach to formulate the translation rules.

With the "traditional" approach liblouis traverses a word from left to
right and looks for matching translation rules. When multiple
competing rules are found the one with the longest word is picked. So
to over-write a previous rule a rule with a longer word has to be
defined by the table writer. This leads to big tables as rules with
long words are required to over-write other rules.

The basic idea was developed by Bue Vester-Andersen and he used this
when creating his Danish tables. He used a corpus of known good
braille translations and manually tweaked the hyphenation points to
incrementally get better translation results.

Bert Frees then developed the idea further such that an automated tool
actually checks which rules have been applied for a faulty
translation. When a rule was picked that caused the wrong translation
it suggests a hyphenation point to prevent this rule from being
applied.

# Status

We have a branch called `bfrees_table_dev` with an experimental tool
for developing translation tables in a more automatic/scientific
fashion. This is largely based on Bue Vester-Andersen's approach for
developing the Danish tables.

This branch also introduces a new syllable opcode (`syllable*`) which
enhances the usefullnes of this approach.

See https://github.com/liblouis/liblouis/pull/11.

# History

The following was extracted from the old wiki.

## 2014-06-19

Bert said:

> - [ ] come up with some well-defined method for developing tables,
> - [ ] write supporting tools for it
> - [ ] and document
>
> The idea is not to make a super-low threshold tool for computer illiterates, developing tables with this method will still require knowledge of the table format. But it will automate things as much as possible, and it will be a guidance for people that don't have a clue about where to begin.
>
> As things look at the moment, the method will be largely based on the approach that Bue uses for his Danish tables.
>
> More info will follow.

## 2014-06-29

Bert said:

> See the [bfrees_table_dev](https://github.com/liblouis/liblouis/pull/11) branch for a first implementation.
>
> I'll now describe my initial idea for the "well-defined method for developing tables". As I said before it's largely based on the approach that Bue Vester-Andersen uses for his Danish tables (which he explained in [this thread](http://www.freelists.org/post/liblouis-liblouisxml/SV-Re-SV-Re-hyphenationbased-contracted-braille-translation-was-specifying-digraphs-in-libelous-tables)). I further expanded on his idea by adding a tool that guesses how a word should be "chunked up" in order to be translated correctly with the `nocross` rules already present in the table. The goal is to be able to work with lists of words with their correct braille translation, provided by users, without having to know anything about the language in question and the hyphenation rules. The generated hyphenation patterns don't need to be related to hyphenation, they are just the result of marks that table developers put in the words in order to inhibit certain contractions and allow other. Word lists could possibly be provided through the web interface that we talked about. Not having to ask users for the correct hyphenation in addition to the correct translation is a major benefit.
>
> Thoughts?

## 2014-07-24

Bert said:

> I further developed the tools. See also https://github.com/liblouis/liblouis/pull/11
>
> The new model is built around the `nocross` and `syllable*` opcodes. `syllable*` is a new experimental opcode I introduced to further exploit the power of hyphenation patterns. Rules with the `syllable*` opcode match when the characters are a syllable, in other words the characters can't cross syllable boundaries (just like nocross) and in addition the beginning and end must coincide with word or syllable boundaries. By using both of these opcodes instead of only `nocross` we allow a certain chunk to have two different contractions depending on the context. I expect this will give even better results.
>
> The individual scripts from before are now combined in a single make file. Most of what could be automated is now automated. In particular the automatic generation of hyphenation patterns is important. The script can compute how each word needs to be chunked up in order to be translated correctly, and then invokes patgen using a non-interactive wrapper script.
>
> The process of table development now consists of running a simple command
>
>     ./make suggestions
>
> then editing a file, running the command again, etc. All the work is supposed to be done in a single working file, both
>
> - adding/removing translation rules, and
> - adding/correcting dictionary entries (text + expected braille + expected hyphenation).
>
> After each change (at each run of ./make suggestions), the working file is parsed, the dictionary and tables are automatically updated, and a new working file is generated. A newly generated working file suggests a number of words that need work. Several hints are presented at each word, such as the set of rules that are currently applied and a set of other existing rules that are possibly relevant.

## 2014-08-05

Bert said:

> Make the following considerations when choosing contractions rules.
>
> - Obviously, contractions need to match the braille system as well as possible, but that's not always easy to verify if you don't know the language/system.
> - It's best to keep contractions as short as possible because in general shorter means fewer.
> - Don't make them too short because in general shorter also means
>   - they need to be inhibited more often (i.e. there will be more hyphen patterns), and
>   - chances are higher that the maximum of two different contractions per string is exceeded (remember it's two because we're using two opcodes: nocross and syllable*)
> - Few and short contractions is more important than few hyphen patterns because contractions need to be readable and understandable whereas patterns are generated and don't need to be looked at.
> - ~~Ideally hyphen patterns should match the hyphenation rules as well as possible because the original idea was to use a single hyphen table file for both translation and hyphenation (see below for a new idea to loosen this constraint).~~

This is not important anymore because the primary reason for including a hyphenation table is to support `nocross`. Line breaking is not handled by Liblouis itself, so it's perfectly possible to use a different table or even a different hyphenator to perform line breaking.

> - When one string has two separate contractions, it might make more sense to assign the `nocross` rule to a particular contraction and the `syllable*` rule to the other.
>
> To conclude, the best strategy is to be conservative in making contractions:
>
> - Don't make contractions too short initially, then can always be split up later.
> - Before adding a contraction check in the dictionary how common it is and only add it when it's evident.

Bert said:

> A new idea is to split the hyphen table in a hyphenation part and a translation part in order to use the same table for both purposes. Patterns of level 1 to x would be active for hyphenation and translation, while patterns of level x+1 to 9 would be active for translation only. The value of x would be configurable with a new liblouis rule. The hyphenation part would, just like the translation part, be generated automatically, but based on an enhanced dictionary with correctly hyphenated words.
>
> The goal should be to have no contractions cancelling hyphenation points. One way to assure this could be to not allow any patterns of an even level in the translation part (TODO: verify this statement!).

//
// description: Antlr4 grammar for cADL primitives, used within Cadl grammar, but also by
//              other languages that allow constraints on primitive objects.
// author:      Thomas Beale <thomas.beale@openehr.org>
// contributors:Pieter Bos <pieter.bos@nedap.com>
// support:     openEHR Specifications PR tracker <https://openehr.atlassian.net/projects/SPECPR/issues>
// copyright:   Copyright (c) 2015 openEHR Foundation <http://www.openEHR.org>
// license:     Apache 2.0 License <http://www.apache.org/licenses/LICENSE-2.0.html>
//

parser grammar Cadl2PrimitiveConstraintsParser;
options { tokenVocab=Cadl2PrimitiveConstraintsLexer; }
import PrimitiveValuesParser;

cInlinePrimitiveObject:
      cInlineOrderedObject
    | cString
    | cTerminologyCode
    | cBoolean
    ;

cInlineOrderedObject:
      cInteger
    | cReal
    | cInlineDTemporalObject
    ;

cInlineDTemporalObject:
      cDate
    | cTime
    | cDateTime
    | cDuration
    ;

// ------------ Primitive type constraints -------------

//
// Each of these previously offered both the singular form (e.g. integerValue) and the
// comma-separated list form (e.g. integerValues) as sibling alternatives. Since
// `xValues: xValue (',' xValue)*` and `xIntervals: xInterval (',' xInterval)*` already accept a
// single value/interval with zero commas, the singular alternative was a strict subset of the
// list alternative, and every bare value/interval was reachable through both - producing the
// same "singular vs one-element-list" FULL AMBIGUITY as the elValueGenerator duplication
// resolved elsewhere in this grammar (e.g. `arity matches {|1..2|}`). The singular alternatives
// are dropped; the list forms already cover them with no loss of expressiveness.
//

cBoolean: booleanValues assumedBooleanValue? ;
assumedBooleanValue: ';' booleanValue ;

cInteger: ( integerValues | integerIntervals ) assumedIntegerValue? ;
assumedIntegerValue: ';' integerValue ;

cReal: ( realValues | realIntervals ) assumedRealValue? ;
assumedRealValue: ';' realValue ;

cDateTime: ( DATE_TIME_CONSTRAINT_PATTERN | dateTimeValues | dateTimeIntervals ) assumedDateTimeValue? ;
assumedDateTimeValue: ';' dateTimeValue ;

cDate: ( DATE_CONSTRAINT_PATTERN | dateValues | dateIntervals ) assumedDateValue? ;
assumedDateValue: ';' dateValue ;

cTime: ( TIME_CONSTRAINT_PATTERN | timeValues | timeIntervals ) assumedTimeValue? ;
assumedTimeValue: ';' timeValue ;

// The inner `durationInterval | durationValue` here is a different, non-overlapping position
// (gated behind DURATION_CONSTRAINT_PATTERN '/'), so it is unaffected by the above.
cDuration: ( DURATION_CONSTRAINT_PATTERN ( '/' ( durationInterval | durationValue ))?
    | durationValues | durationIntervals ) assumedDurationValue?
    ;
assumedDurationValue: ';' durationValue ;

cString: ( stringValues | DELIMITED_REGEX ) assumedStringValue? ;
assumedStringValue: ';' stringValue ;

// ADL2 term types: [ac3], [ac3; at5], [at5]
// NOTE: an assumed at-code (the ';' AT_CODE pattern) can only occur after an ac-code not after the single at-code
// TPFP: the 3rd branch using IDs should be removed; the first two patterns are correct
cTerminologyCode:
      '[' ( AC_CODE ( ';' AT_CODE )? | AT_CODE ) ']'
    | LOCAL_TERM_CODE_ID ( ';' LOCAL_TERM_CODE_ID )?
    | LOCAL_TERM_CODE_ID (',' LOCAL_TERM_CODE_ID)+
    ;

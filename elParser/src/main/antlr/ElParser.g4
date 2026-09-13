//
//  description: Antlr4 grammar for openEHR Expression Language baed on BMM meta-model.
//  author:      Thomas Beale <thomas.beale@openehr.org>
//  contributors:Pieter Bos <pieter.bos@nedap.com>
//  support:     openEHR Specifications PR tracker <https://openehr.atlassian.net/projects/SPECPR/issues>
//  copyright:   Copyright (c) 2016- openEHR Foundation <http://www.openEHR.org>
//  license:     Apache 2.0 License <http://www.apache.org/licenses/LICENSE-2.0.html>
//

parser grammar ElParser;
options { tokenVocab=ElLexer; }
import Cadl2Parser;


// ========================== Type names ==========================

typeId: simpleTypeId | genericTypeId ;

simpleTypeId: simpleTypeName typeValueConstraint? ;
simpleTypeName: UC_ID ;
typeValueConstraint: SYM_LEFT_GUILLEMET namespaceId SYM_RIGHT_GUILLEMET ;

// a namespace id has at least one '.'
namespaceId: namespaceSegmentId ( '.' namespaceSegmentId )+ ;
namespaceSegmentId: LC_ID | UC_ID | WEB_ID ;

genericTypeId: simpleTypeName '<' typeId ( ',' typeId )* '>' ;

// ========================== EL Expressions ==========================

//
// Expressions are either a single unified operator/leaf expression (elExpr), or a tuple.
//
// elExpr is a single left-recursive precedence hierarchy covering Boolean connectives,
// comparisons, matches-constraints, and arithmetic operators, bottoming out at exactly one
// leaf/atom production (elAtom). This is deliberate: earlier revisions kept separate
// elBooleanExpr / elArithmeticExpr / elObjectComparisonExpr rules that each independently
// admitted a bare elValueGenerator (or other untyped leaf) as their own base case. Since the
// grammar cannot know the type of an identifier/reference at parse time, those parallel leaf
// paths produced genuine ANTLR ambiguities ("FULL AMBIGUITY") for any bare reference, or
// comparison between two bare references (e.g. `lower = upper`), because the same input was
// simultaneously derivable as a Boolean-leaf, an arithmetic-leaf, and a simple-terminal. A
// single left-recursive rule has, by construction, exactly one no-operator ("just an atom")
// derivation, so that class of ambiguity cannot arise. Type legality of individual operators
// (e.g. ∧ only applying to numeric operands) is left to semantic analysis, not syntax.
//
// The same duplication existed for the two MATCHES forms: an earlier revision kept
// `elExpr matches {cInlineOrderedObject}` (for ordered/arithmetic constraints) and
// `elExpr matches {cObjectMatcher}` (general) as separate alternatives, but cObjectMatcher
// (via cInlinePrimitiveObject) already includes cInlineOrderedObject as one of its own
// alternatives - so it is a strict superset, and any ordered constraint was always
// simultaneously valid under both, producing the same class of FULL AMBIGUITY (e.g.
// `arity matches {|1..2|}`). There is now a single #elExprMatches alternative using
// cObjectMatcher, which loses no expressiveness since it already accepts everything
// cInlineOrderedObject did.
//
elExpression:
      elExpr
    | elTuple
    ;

// Alternatives are listed tightest-binding first, per ANTLR4's left-recursion precedence
// convention, matching conventional operator precedence: arithmetic binds tighter than
// comparison, which binds tighter than the logical connectives (¬ tightest, ⇒ loosest), with
// the quantifiers and the ternary form loosest of all, and the bare atom as the base case.
//
// elForAllExpr / elThereExistsExpr are deliberately direct (prefix-style) alternatives of
// elExpr itself - like SYM_NOT - rather than nested inside elAtom. Both have an unbounded body
// ('¦' elExpr) that should extend across as much of the following expression as possible (e.g.
// `∀ i:items ¦ i.type = "ELEMENT"` must bind as `∀i:items ¦ (i.type = "ELEMENT")`, not
// `(∀i:items ¦ i.type) = "ELEMENT"`). A prefix alternative of a left-recursive rule gets its
// nested elExpr call bound at its OWN precedence floor by ANTLR4's left-recursion elimination
// (exactly how SYM_NOT already works), so placing them at the loosest tier makes their body
// greedily consume every looser-or-equal operator with no ambiguity. Nesting them inside elAtom
// instead (as a plain, non-precedence-aware alternative) is what originally made the completed-
// but-truncated quantifier available as an ordinary atom for an enclosing operator to wrap
// around - a second, spurious derivation of the same input, reported as FULL AMBIGUITY.
elExpr:
      <assoc=right> elExpr '^' elExpr                                  #elExprExp
    | elExpr ( '/' | SYM_ASTERISK | '%' ) elExpr                        #elExprMultDiv
    | elExpr ( '+' | '-' ) elExpr                                        #elExprAddSub
    | elExpr SYM_MATCHES '{' cObjectMatcher '}'                           #elExprMatches
    | elExpr elComparisonBinop elExpr                                       #elExprCompare
    | SYM_NOT elExpr                                                        #elExprNot
    | elExpr SYM_AND elExpr                                                  #elExprAnd
    | elExpr SYM_XOR elExpr                                                   #elExprXor
    | elExpr SYM_OR elExpr                                                     #elExprOr
    | elExpr SYM_IMPLIES elExpr                                                 #elExprImplies
    | SYM_FOR_ALL elVariableId ':' elValueGenerator '¦' elExpr                   #elExprForAll
    | SYM_THERE_EXISTS elVariableId ':' elValueGenerator '¦' elExpr               #elExprThereExists
    | elExpr '?' elSimpleTerminal ':' elSimpleTerminal                             #elExprTernary
    | elAtom                                                                        #elExprAtom
    ;

//
// The usual binary comparison operators.
//
elComparisonBinop:
      SYM_EQ
    | SYM_NE
    | SYM_GT
    | SYM_LT
    | SYM_LE
    | SYM_GE
    ;

//
// The single canonical leaf of elExpr. Every kind of terminal value (literal, reference,
// function call, void-comparison, decision table other than the ternary form, or parenthesised
// sub-expression) is reachable from here, and from nowhere else in the elExpr hierarchy, so it
// can never compete with itself for the same input.
//
// Note: elForAllExpr / elThereExistsExpr and dlBinaryChoice (the ternary form) are deliberately
// NOT included here - see the note on elExpr above for the former, and on dlDecisionTable below
// for the latter. Each has a body/condition that is itself an unbounded elExpr with no leading
// terminal, so folding either into elAtom would create indirect left recursion (elExpr -> elAtom
// -> ... -> elExpr with no token consumed) and, for the quantifiers, would also reintroduce a
// scope-boundary ambiguity. Both are instead inlined directly as elExpr's own left-recursive
// alternatives, which ANTLR4's left-recursion elimination handles natively.
//
elAtom:
      booleanValue
    | elArithmeticValue
    | stringValue
    | characterValue
    | termCodeValue
    | primitiveStructure
    | elVoidComparison
    | dlDecisionTable
    | '(' elExpr ')'
    | elValueGenerator
    ;

elArithmeticValue:
      integerValue
    | realValue
    | dateValue
    | dateTimeValue
    | timeValue
    | durationValue
    ;

//
// This is the equivalent of aaa /= Void, or similar. We use instead the form ∃aaa
//
elVoidComparison: SYM_THERE_EXISTS elValueGenerator ;

//
// -------------------------- tuples -----------------------------
//

elTuple: '[' elExpression ( ',' elExpression )+ ']';

//
// -------------------------- value-generating expressions -----------------------------
//

//
// A narrower terminal, used where only a leaf value (no operators) is syntactically valid,
// e.g. decision-table branches and ternary results.
//
elSimpleTerminal:
      booleanValue
    | elArithmeticValue
    | stringValue
    | termCodeValue
    | primitiveStructure
    | elValueGenerator
    ;

//
// TODO: Can't syntactically distinguish between a local variable
//       and a property or constant reference.
//
elValueGenerator:
      SYM_SELF
    | elBareRef
    | elScopedFeatureRef
    ;

//
// An unscoped reference of some kind
// Will map to EL_WRITABLE_VARIABLE or EL_PROPERTY_REF (unscoped)
//
elBareRef:
      elInstantiableRef
    | elFunctionCall
    | elConstantId
    ;

//
// Instantiable feature refs; may be the target of an assignment
//
elInstantiableRef:
      SYM_RESULT
    | elBoundVariableId
    | elVariableId
    ;


//
// Scoped feature references. Has to have at least one scoping element, either a
// class name and then any number of bareRefs. Will map to any ElValueGenerator (scoped)
//
elScopedFeatureRef: elScoper elBareRef ;

elScoper: ( typeId '.' )?  ( elBareRef '.' )+ ;

//
// A variable bound to a data source, lexical form '$xxxx'
// TODO: analyse how a boundVariableId can be created as a built-in feature
//
elBoundVariableId: BOUND_VARIABLE_ID ;

//
// A 'variable' reference could be to a property; parameter; local variable. The parser cannot know
// which one, it depends on the context e.g. being in an invariant or being in a routine pre-condition
// or statement.
//
elVariableId: elLcId ;

elConstantId: UC_ID ;

//
// Function calls: Build a BmmFunctionCall object
//
elFunctionCall: elLcId '(' elArgsList? ')' ;

elArgsList: elExpression ( ',' elExpression )* ;

//
// -------------------------- decision tables -----------------------------
//

// Ugly, but we need to allow certain keywords as routine names; the following
// is a hard-wired list of names that will have been matched as keyowods, rather than
// LC_ID
elLcId:
          LC_ID
        | SYM_FOR_ALL
        | SYM_THERE_EXISTS
        | SYM_MATCHES
        | SYM_ASSERT
        | SYM_CARDINALITY
        | SYM_EXISTENCE
        | SYM_OCCURRENCES
        ;

//
// The ternary form (dlBinaryChoice / 'cond ? a : b') is not part of this rule - see the note
// on elAtom above; it is inlined directly into elExpr as #elExprTernary.
//
dlDecisionTable:
      dlCaseTable
    | dlConditionTable
    ;

dlCaseTable:
      dlSimpleCaseTable
    | dlGeneralCaseTable
    ;

//
// condition chains (if/then statement equivalent)
// choice in
//   =========================================================
//   er_positive and
//   her2_negative and
//   not ki67.in_range (#high):    #luminal_A,
//   ---------------------------------------------------------
//   er_positive and
//   her2_negative and
//   ki67.in_range (#high):        #luminal_B_HER2_negative,
//   ---------------------------------------------------------
//   *:                            #none
//   =========================================================
//
dlConditionTable: SYM_CHOICE SYM_IN BLOCK_DELIM ( dlConditionBranch ',' )+ ( dlConditionBranch | dlConditionDefaultBranch ) BLOCK_DELIM ;

dlConditionBranch: elExpr ':' elExpression ;

dlConditionDefaultBranch: SYM_ASTERISK ':' elExpression ;

//
// Case tables, e.g.:
//     Result := case qCSI_score in
//        ============================
//        0:          expr0,
//        ----------------------------
//        |1..2|:     expr1,
//        ----------------------------
//        |3..5|:     expr2,
//        ----------------------------
//        |6..8|:     expr3,
//        ----------------------------
//        |≥ 9|:      expr4
//        ============================
//     ;
//
dlGeneralCaseTable: SYM_CASE elExpression SYM_IN BLOCK_DELIM ( dlGeneralCaseBranch ',' )+ ( dlGeneralCaseBranch | dlGeneralCaseDefaultBranch ) BLOCK_DELIM ;

dlGeneralCaseBranch: primitiveObject ':' elExpression ;

dlGeneralCaseDefaultBranch: SYM_ASTERISK ':' elExpression ;

//
// Simple value-based (typed) Case tables, e.g.:
// case gfr_range in
//   =================
//   |>20|:      1,
//   |10..20|:   0.75,
//   |<10|:      0.5
//   =================
//   ;
//
dlSimpleCaseTable: SYM_CASE elSimpleTerminal SYM_IN BLOCK_DELIM ( dlSimpleCaseBranch ',' )+ ( dlSimpleCaseBranch | dlSimpleCaseDefaultBranch ) BLOCK_DELIM ;

dlSimpleCaseBranch: primitiveObject ':' elSimpleTerminal ;

dlSimpleCaseDefaultBranch: SYM_ASTERISK ':' elSimpleTerminal ;

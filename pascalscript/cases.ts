// Explicit oracles. Map only the behavior under test, not incidental syntax.
export const fixtures = [
  [
    "pointers",
    "dereference nil stdlib-inc stdlib-integer",
    `var p: ^Integer; n: Integer;
begin
  if p = nil then WriteLn('empty');
  p := @n; p^ := 41; Inc(p^); WriteLn(n)
end.`,
    "empty\n42"
  ],
  [
    "classes",
    "class constructor destructor inherited private public published protected property virtual override as is",
    `type Counter = class
private n: Integer;
protected procedure Step;
public constructor Create(start: Integer);
  function Score: Integer; virtual;
  destructor Destroy; virtual;
published property Count: Integer read n write n;
end;
Bonus = class(Counter)
  function Score: Integer; override;
end;
constructor Counter.Create(start: Integer); begin n := start end;
procedure Counter.Step; begin Inc(n) end;
function Counter.Score: Integer; begin Result := n end;
function Bonus.Score: Integer; begin Step; Result := inherited Score + 1 end;
destructor Counter.Destroy; begin WriteLn('released') end;
var a: Counter; b: Bonus;
begin
  a := Bonus.Create(20);
  if a is Bonus then begin b := a as Bonus; b.Count := b.Count * 2 end;
  WriteLn(a.Score); a.Free
end.`,
    "42\nreleased"
  ],
  [
    "unit-life",
    "unit interface implementation initialization finalization",
    `unit Probe;
interface function Answer: Integer;
implementation function Answer: Integer; begin Result := 42 end;
initialization WriteLn(Answer)
finalization WriteLn('closed') end.`,
    "42\nclosed"
  ],
  [
    "linked",
    "uses external export",
    `uses Offset;
function Double(n: Integer): Integer; external 'Provider.Twice';
function Answer: Integer; export; begin Result := Double(Start) end;
begin WriteLn(Answer) end.`,
    "42"
  ],
  [
    "jump",
    "label goto",
    `label Again, Done;
var n: Integer;
begin
  Again: Inc(n); if n < 3 then goto Again;
  goto Done; WriteLn(0);
  Done: WriteLn(n)
end.`,
    "3"
  ],
  [
    "block",
    "begin end period openround closeround semicolon",
    `begin WriteLn(7); end.`,
    "7"
  ],
  [
    "names",
    "identifier var colon assignment",
    `var Count: Integer;
begin count := 42; WriteLn(COUNT); end.`,
    "42"
  ],
  [
    "spacing",
    "comment whitespace",
    `begin {ignore WriteLn(0)}
    WriteLn( (* skip *) 19 ); // trailing comment
end.`,
    "19"
  ],
  ["quotes", "string", `begin WriteLn('can''t' + ' stop'); end.`, "can't stop"],
  ["hex", "hexint", `begin WriteLn($2A); end.`, "42"],
  ["code", "char", `begin WriteLn(#65); end.`, "A"],
  [
    "numbers",
    "integer plus minus multiply",
    `begin WriteLn(11 - 2 * 4 + 9); end.`,
    "12"
  ],
  ["fraction", "real divide", `begin WriteLn(7.5 / 3); end.`, "2.5"],
  ["quotient", "div mod", `begin WriteLn((23 div 5) * 10 + (23 mod 5)); end.`, "43"],
  ["bits", "shl shr xor", `begin WriteLn(((3 shl 4) shr 1) xor 5); end.`, "29"],
  [
    "branch",
    "if then else equal",
    `begin if 1 = 2 then WriteLn(0) else WriteLn(8); end.`,
    "8"
  ],
  [
    "logic",
    "and or not notequal less greater",
    `begin
  if (2 <> 3) and not ((4 < 3) or (1 > 2)) then WriteLn(6);
end.`,
    "6"
  ],
  [
    "bounds",
    "lessequal greaterequal",
    `begin if (2 <= 2) and (3 >= 3) then WriteLn(9); end.`,
    "9"
  ],
  [
    "constant",
    "const program",
    `program Demo; const Answer = 42; begin WriteLn(Answer); end.`,
    "42"
  ],
  [
    "count",
    "for to do comma",
    `var i, total: Integer;
begin total := 0; for i := 1 to 4 do total := total + i; WriteLn(total); end.`,
    "10"
  ],
  [
    "reverse",
    "downto",
    `var i: Integer; begin for i := 3 downto 1 do WriteLn(i); end.`,
    "3\n2\n1"
  ],
  [
    "pretest",
    "while",
    `var n: Integer;
begin n := 1; while n < 10 do n := n * 2; WriteLn(n); end.`,
    "16"
  ],
  [
    "posttest",
    "repeat until",
    `var n: Integer;
begin n := 0; repeat n := n + 3; until n >= 5; WriteLn(n); end.`,
    "6"
  ],
  [
    "select",
    "case of",
    `begin case 2 of 1: WriteLn(1); 2: WriteLn(22); end; end.`,
    "22"
  ],
  [
    "function",
    "function",
    `function Square(x: Integer): Integer;
begin Result := x * x; end;
begin WriteLn(Square(6)); end.`,
    "36"
  ],
  [
    "reference",
    "procedure",
    `var n: Integer;
procedure Bump(var x: Integer); begin x := x + 1; end;
begin n := 9; Bump(n); WriteLn(n); end.`,
    "10"
  ],
  [
    "fields",
    "type record",
    `type Pair = record x, y: Integer; end;
var p: Pair; begin p.x := 4; p.y := 9; WriteLn(p.y - p.x); end.`,
    "5"
  ],
  [
    "index",
    "array openblock closeblock twodots",
    `var a: array[1..2] of Integer;
begin a[1] := 3; a[2] := 7; WriteLn(a[1] + a[2]); end.`,
    "10"
  ],
  [
    "record-copy",
    "record",
    `type Sample = record values: array[2..3] of Integer; end;
var a, b: Sample;
begin
  a.values[2] := 13; b := a; b.values[2] := 21;
  WriteLn(a.values[2], '/', b.values[2]);
end.`,
    "13/21"
  ],
  [
    "membership",
    "set in",
    `type Flags = set of Byte;
var base, changed: Flags;
begin
  base := [2..4, 255]; changed := base;
  Exclude(changed, 3); Include(changed, 64);
  if (3 in base) and not (3 in changed) then WriteLn('copy');
  if (64 in changed) and (255 in changed) then WriteLn('high');
end.`,
    "copy\nhigh"
  ],
  [
    "set-algebra",
    "set in",
    `type Bits = set of Byte;
var a, b, c: Bits; i: Integer;
begin
  a := [1..3]; b := [3..5]; c := (a + b) - (a * b);
  for i := 0 to 6 do if i in c then WriteLn(i);
end.`,
    "1\n2\n4\n5"
  ],
  [
    "deferred",
    "forward",
    `function Scale(n: Integer): Integer; forward;
function Total(n: Integer): Integer;
begin Result := Scale(n) + Scale(n + 1); end;
function Scale;
begin Result := n * 3; end;
begin WriteLn(Total(4)); end.`,
    "27"
  ],
  [
    "output-parameter",
    "out",
    `var answer: Integer;
procedure Split(n: Integer; out rest: Integer);
begin rest := n mod 7; end;
begin answer := 99; Split(31, answer); WriteLn(answer); end.`,
    "3"
  ],
  [
    "early-return",
    "exit",
    `function Clamp(n: Integer): Integer;
begin Result := 0; if n < 0 then Exit; Result := n; end;
begin WriteLn(Clamp(-3), '/', Clamp(8)); end.`,
    "0/8"
  ],
  [
    "case-ranges",
    "case twodots else",
    `var i: Integer;
begin
  for i := 1 to 5 do
    case i of
      1, 5: WriteLn('edge');
      2..3: WriteLn(i);
    else WriteLn('other'); end;
end.`,
    "edge\n2\n3\nother\nedge"
  ],
  [
    "resize",
    "array stdlib-setlength stdlib-length stdlib-high",
    `var data: array of Integer;
begin
  SetLength(data, 2); data[0] := 17; data[1] := 23;
  SetLength(data, 1); SetLength(data, 3);
  WriteLn(Length(data), '/', data[0], '/', data[1], '/', High(data));
end.`,
    "3/17/0/2"
  ],
  ["ordinals", "ord", `begin WriteLn(Ord(3 < 5), '/', Ord(5 < 3)); end.`, "1/0"],
  ["character", "chr", `begin WriteLn(Chr(90)); end.`, "Z"],
  [
    "rounding",
    "real stdlib-round stdlib-trunc",
    `begin WriteLn(Round(4.5), '/', Round(5.5), '/', Trunc(-3.75)); end.`,
    "4/6/-3"
  ],
  [
    "conversion",
    "integer string stdlib-inttostr stdlib-strtoint stdlib-strtointdef",
    `begin WriteLn(IntToStr(StrToInt('37') + StrToIntDef('bad', 5))); end.`,
    "42"
  ],
  [
    "substring",
    "string stdlib-string stdlib-trim stdlib-uppercase stdlib-copy stdlib-pos stdlib-delete stdlib-insert",
    `var s: String;
begin
  s := Trim('  blue sky  ');
  WriteLn(UpperCase(Copy(s, Pos('sky', s), 5)));
  Delete(s, 1, 4); Insert('clear', s, 1); WriteLn(s);
end.`,
    "SKY\nclear sky"
  ],
  [
    "callback-address",
    "addressof",
    `type Convert = function(n: Integer): Integer;
var f: Convert;
function Double(n: Integer): Integer;
begin Result := n * 2; end;
begin f := @Double; WriteLn(f(21)); end.`,
    "42"
  ],
  [
    "record-scope",
    "with",
    `type Pair = record x, y: Integer; end;
var p: Pair; x: Integer;
begin
  x := 10; p.x := 3; p.y := 4;
  with p do begin x := x + y; y := x * 2; end;
  WriteLn(x, '/', p.x, '/', p.y);
end.`,
    "10/7/14"
  ],
  [
    "handle-error",
    "except",
    `var n: Integer;
begin
  for n := 0 to 1 do
    try WriteLn(8 div n); except WriteLn('caught'); end;
  WriteLn('done');
end.`,
    "caught\n8\ndone"
  ],
  [
    "cleanup",
    "try finally",
    `begin try WriteLn(1); finally WriteLn(2); end; end.`,
    "1\n2"
  ],
  [
    "scalar-small",
    "stdlib-byte stdlib-shortint stdlib-word stdlib-smallint stdlib-longint",
    `var x0: Byte; x1: ShortInt; x2: Word; x3: SmallInt; x4: LongInt;
begin
  x0 := 250; x1 := -110; x2 := 65000; x3 := -32000; x4 := -345678;
  WriteLn(x0, '/', x1, '/', x2, '/', x3, '/', x4);
end.`,
    "250/-110/65000/-32000/-345678"
  ],
  [
    "scalar-unsigned",
    "stdlib-longword stdlib-cardinal",
    `var x0: LongWord; x1: Cardinal;
begin
  x0 := 4000000000; x1 := 3000000000;
  WriteLn(x0, '/', x1);
end.`,
    "4000000000/3000000000"
  ],
  [
    "scalar-wide",
    "stdlib-int64 stdlib-uint64 stdlib-nativeint stdlib-nativeuint",
    `var x0: Int64; x1: UInt64; x2: NativeInt; x3: NativeUInt;
begin
  x0 := -5000000000; x1 := 6000000000; x2 := -40000; x3 := 70000;
  WriteLn(x0, '/', x1, '/', x2, '/', x3);
end.`,
    "-5000000000/6000000000/-40000/70000"
  ],
  [
    "scalar-real",
    "stdlib-single stdlib-double stdlib-extended",
    `var x0: Single; x1: Double; x2: Extended;
begin
  x0 := 1.25; x1 := -2.5; x2 := 3.75;
  WriteLn(x0, '/', x1, '/', x2);
end.`,
    "1.25/-2.5/3.75"
  ],
  [
    "scalar-currency",
    "stdlib-currency",
    `var x0: Currency;
begin
  x0 := 12.125;
  WriteLn(x0);
end.`,
    "12.125"
  ],
  [
    "scalar-chars",
    "stdlib-ansichar stdlib-char stdlib-widechar",
    `var x0: AnsiChar; x1: Char; x2: WideChar;
begin
  x0 := 'A'; x1 := 'B'; x2 := 'C';
  WriteLn(x0, '/', x1, '/', x2);
end.`,
    "A/B/C"
  ],
  [
    "scalar-strings",
    "stdlib-widestring stdlib-unicodestring stdlib-ansistring stdlib-nativestring stdlib-anystring stdlib-tbtstring",
    `var x0: WideString; x1: UnicodeString; x2: AnsiString; x3: NativeString; x4: AnyString; x5: tbtString;
begin
  x0 := 'wide'; x1 := 'unicode'; x2 := 'ansi'; x3 := 'native'; x4 := 'any'; x5 := 'bytes';
  WriteLn(x0, '/', x1, '/', x2, '/', x3, '/', x4, '/', x5);
end.`,
    "wide/unicode/ansi/native/any/bytes"
  ],
  [
    "pchar-text",
    "stdlib-pchar",
    `var p: PChar;
begin p := 'text'; WriteLn(p); end.`,
    "text"
  ],
  [
    "pansichar-text",
    "stdlib-pansichar",
    `var p: PAnsiChar;
begin p := 'bytes'; WriteLn(p); end.`,
    "bytes"
  ],
  [
    "truth",
    "stdlib-boolean stdlib-true stdlib-false",
    `var a,b: Boolean;
begin
  a := True; b := False; WriteLn(Ord(a), Ord(b));
end.`,
    "10"
  ],
  [
    "bool-widths",
    "stdlib-longbool stdlib-wordbool stdlib-bytebool",
    `var a: LongBool; b: WordBool; c: ByteBool;
begin
  a := True; b := False; c := not b; WriteLn(Ord(a), Ord(b), Ord(c));
end.`,
    "101"
  ],
  [
    "method",
    "stdlib-anymethod",
    `procedure Hello; begin WriteLn('called') end;
var f: AnyMethod;
begin
  f := @Hello; f;
end.`,
    "called"
  ],
  [
    "assigned",
    "stdlib-assigned",
    `var p: ^Integer; n: Integer;
begin
  WriteLn(Ord(Assigned(p))); p := @n; WriteLn(Ord(Assigned(p)));
end.`,
    "0\n1"
  ],
  [
    "resize-alias",
    "stdlib-setarraylength stdlib-getarraylength",
    `var a: array of Integer;
begin
  SetArrayLength(a, 3); a[1] := 7; SetArrayLength(a, 2); WriteLn(GetArrayLength(a), a[1]);
end.`,
    "27"
  ],
  [
    "lower-bound",
    "stdlib-low stdlib-dec",
    `var a: array[4..6] of Integer; n: Integer;
begin
  n := Low(a); Dec(n); WriteLn(n);
end.`,
    "3"
  ],
  [
    "set-update",
    "stdlib-include stdlib-exclude",
    `type Flags = set of Byte; var a: Flags;
begin
  a := [2]; Include(a, 5); Exclude(a, 2); WriteLn(Ord(5 in a), Ord(2 in a));
end.`,
    "10"
  ],
  [
    "edit-narrow",
    "stdlib-strget stdlib-strset",
    `var s: String;
begin
  s := 'cat'; WriteLn(StrGet(s, 2)); StrSet('u', 2, s); WriteLn(s);
end.`,
    "a\ncut"
  ],
  [
    "edit-wide",
    "stdlib-wstrget stdlib-wstrset",
    `var s: WideString;
begin
  s := 'cat'; WriteLn(WStrGet(s, 2)); WStrSet('u', 2, s); WriteLn(s);
end.`,
    "a\ncut"
  ],
  [
    "read-expression",
    "stdlib-strget2",
    `begin
  WriteLn(StrGet2('abcd', 3));
end.`,
    "c"
  ],
  [
    "fold",
    "stdlib-lowercase stdlib-ansiuppercase stdlib-ansilowercase",
    `begin
  WriteLn(LowerCase('Ab'), AnsiUpperCase('cD'), AnsiLowerCase('EF'));
end.`,
    "abCDef"
  ],
  [
    "trig",
    "stdlib-sin stdlib-cos stdlib-pi",
    `begin
  WriteLn(Round(100 * Sin(Pi / 6)), Round(100 * Cos(Pi)));
end.`,
    "50-100"
  ],
  [
    "roots",
    "stdlib-sqrt stdlib-abs",
    `begin
  WriteLn(Sqrt(Abs(-81)));
end.`,
    "9"
  ],
  [
    "integral",
    "stdlib-int",
    `begin
  WriteLn(Int(-3.75));
end.`,
    "-3"
  ],
  [
    "float-text",
    "stdlib-floattostr stdlib-strtofloat",
    `begin
  WriteLn(FloatToStr(StrToFloat('2.75') + 1));
end.`,
    "3.75"
  ],
  [
    "padding",
    "stdlib-padl stdlib-padr stdlib-padz",
    `begin
  WriteLn('[', PadL('ab', 4), PadR('c', 3), PadZ('7', 3), ']');
end.`,
    "[  abc  007]"
  ],
  [
    "repeat-char",
    "stdlib-replicate stdlib-stringofchar",
    `begin
  WriteLn(Replicate('a', 3), StringOfChar('-', 2));
end.`,
    "aaa--"
  ],
  [
    "unsigned-text",
    "stdlib-uinttostr",
    `begin
  WriteLn(UIntToStr(4000000000));
end.`,
    "4000000000"
  ],
  [
    "int64-text",
    "stdlib-strtoint64 stdlib-int64tostr stdlib-strtoint64def",
    `begin
  WriteLn(Int64ToStr(StrToInt64('-5000000000') + 1), '/', StrToInt64Def('bad', 9));
end.`,
    "-4999999999/9"
  ],
  [
    "uint64-text",
    "stdlib-strtouint64 stdlib-uint64tostr stdlib-strtouint64def",
    `begin
  WriteLn(UInt64ToStr(StrToUInt64('6000000000') + 1), '/', StrToUInt64Def('bad', 9));
end.`,
    "6000000001/9"
  ],
  [
    "size",
    "stdlib-sizeof",
    `var n: Integer;
begin
  WriteLn(SizeOf(n));
end.`,
    "4"
  ],
  [
    "variant-codes-0",
    "stdlib-varempty stdlib-varnull stdlib-varsmallint stdlib-varinteger stdlib-varsingle stdlib-vardouble stdlib-varcurrency stdlib-vardate stdlib-tvartype",
    `var v: TVarType;
begin
  v := varEmpty; WriteLn(Ord(v));
  v := varNull; WriteLn(Ord(v));
  v := varSmallInt; WriteLn(Ord(v));
  v := varInteger; WriteLn(Ord(v));
  v := varSingle; WriteLn(Ord(v));
  v := varDouble; WriteLn(Ord(v));
  v := varCurrency; WriteLn(Ord(v));
  v := varDate; WriteLn(Ord(v));
end.`,
    "0\n1\n2\n3\n4\n5\n6\n7"
  ],
  [
    "variant-codes-8",
    "stdlib-varolestr stdlib-vardispatch stdlib-varerror stdlib-varboolean stdlib-varvariant stdlib-varunknown stdlib-varshortint stdlib-varbyte",
    `var v: TVarType;
begin
  v := varOleStr; WriteLn(Ord(v));
  v := varDispatch; WriteLn(Ord(v));
  v := varError; WriteLn(Ord(v));
  v := varBoolean; WriteLn(Ord(v));
  v := varVariant; WriteLn(Ord(v));
  v := varUnknown; WriteLn(Ord(v));
  v := varShortInt; WriteLn(Ord(v));
  v := varByte; WriteLn(Ord(v));
end.`,
    "8\n9\n10\n11\n12\n13\n16\n17"
  ],
  [
    "variant-codes-16",
    "stdlib-varword stdlib-varlongword stdlib-varint64 stdlib-varstrarg stdlib-varany stdlib-varstring stdlib-vartypemask stdlib-vararray",
    `var v: TVarType;
begin
  v := varWord; WriteLn(Ord(v));
  v := varLongWord; WriteLn(Ord(v));
  v := varInt64; WriteLn(Ord(v));
  v := varStrArg; WriteLn(Ord(v));
  v := varAny; WriteLn(Ord(v));
  v := varString; WriteLn(Ord(v));
  v := varTypeMask; WriteLn(Ord(v));
  v := varArray; WriteLn(Ord(v));
end.`,
    "18\n19\n20\n72\n257\n256\n4095\n8192"
  ],
  [
    "variant-codes-24",
    "stdlib-varbyref stdlib-varustring",
    `var v: TVarType;
begin
  v := varByRef; WriteLn(Ord(v));
  v := varUString; WriteLn(Ord(v));
end.`,
    "16384\n258"
  ],
  [
    "error-codes-0",
    "stdlib-ernoerror stdlib-ercannotimport stdlib-erinvalidtype stdlib-erinternalerror stdlib-erinvalidheader stdlib-erinvalidopcode stdlib-erinvalidopcodeparameter stdlib-ernomainproc stdlib-tifexception",
    `var v: TIFException;
begin
  v := ErNoError; WriteLn(Ord(v));
  v := erCannotImport; WriteLn(Ord(v));
  v := erInvalidType; WriteLn(Ord(v));
  v := ErInternalError; WriteLn(Ord(v));
  v := erInvalidHeader; WriteLn(Ord(v));
  v := erInvalidOpcode; WriteLn(Ord(v));
  v := erInvalidOpcodeParameter; WriteLn(Ord(v));
  v := erNoMainProc; WriteLn(Ord(v));
end.`,
    "0\n1\n2\n3\n4\n5\n6\n7"
  ],
  [
    "error-codes-8",
    "stdlib-eroutofglobalvarsrange stdlib-eroutofprocrange stdlib-eroutofrange stdlib-eroutofstackrange stdlib-ertypemismatch stdlib-erunexpectedeof stdlib-erversionerror stdlib-erdividebyzero",
    `var v: TIFException;
begin
  v := erOutOfGlobalVarsRange; WriteLn(Ord(v));
  v := erOutOfProcRange; WriteLn(Ord(v));
  v := ErOutOfRange; WriteLn(Ord(v));
  v := erOutOfStackRange; WriteLn(Ord(v));
  v := ErTypeMismatch; WriteLn(Ord(v));
  v := erUnexpectedEof; WriteLn(Ord(v));
  v := erVersionError; WriteLn(Ord(v));
  v := ErDivideByZero; WriteLn(Ord(v));
end.`,
    "8\n9\n10\n11\n12\n13\n14\n15"
  ],
  [
    "error-codes-16",
    "stdlib-ermatherror stdlib-ercouldnotcallproc stdlib-eroutofrecordrange stdlib-eroutofmemory stdlib-erexception stdlib-ernullpointerexception stdlib-ernullvarianterror stdlib-erinterfacenotsupported",
    `var v: TIFException;
begin
  v := ErMathError; WriteLn(Ord(v));
  v := erCouldNotCallProc; WriteLn(Ord(v));
  v := erOutofRecordRange; WriteLn(Ord(v));
  v := erOutOfMemory; WriteLn(Ord(v));
  v := erException; WriteLn(Ord(v));
  v := erNullPointerException; WriteLn(Ord(v));
  v := erNullVariantError; WriteLn(Ord(v));
  v := erInterfaceNotSupported; WriteLn(Ord(v));
end.`,
    "16\n17\n18\n19\n20\n21\n22\n23"
  ],
  [
    "error-codes-24",
    "stdlib-ercustomerror",
    `var v: TIFException;
begin
  v := erCustomError; WriteLn(Ord(v));
end.`,
    "24"
  ],
  [
    "variant-state",
    "stdlib-variant stdlib-unassigned stdlib-varisempty stdlib-varisclear stdlib-null stdlib-varisnull stdlib-vartype",
    `var v: Variant;
begin
  v := Unassigned; WriteLn(Ord(VarIsEmpty(v)), Ord(VarIsClear(v)), VarType(v));
  v := Null; WriteLn(Ord(VarIsNull(v)), Ord(VarIsEmpty(v)), VarType(v));
end.`,
    "110\n101"
  ],
  [
    "variant-array",
    "stdlib-tvariantarray",
    `var a: TVariantArray;
begin
  SetLength(a, 2); a[1] := 42; WriteLn(a[1]);
end.`,
    "42"
  ],
  [
    "non-array-get",
    "stdlib-vararrayget",
    `var v: Variant;
begin
  v := 42; try WriteLn(VarArrayGet(v, 0)) except WriteLn('not array') end;
end.`,
    "not array"
  ],
  [
    "non-array-set",
    "stdlib-vararrayset",
    `var v: Variant;
begin
  v := 42; try VarArraySet(7, 0, v) except WriteLn('not array') end;
end.`,
    "not array"
  ],
  [
    "error-message",
    "stdlib-exceptiontostring",
    `begin
  WriteLn(ExceptionToString(erCustomError, 'bad value'));
  WriteLn(ExceptionToString(erDivideByZero, ''));
end.`,
    "bad value\ndivide by Zero"
  ],
  [
    "throw",
    "stdlib-raiseexception stdlib-exceptiontype stdlib-exceptionparam",
    `begin
  try RaiseException(erCustomError, 'oops') except WriteLn(Ord(ExceptionType), '/', ExceptionParam) end;
end.`,
    "24/oops"
  ],
  [
    "rethrow",
    "stdlib-raiselastexception",
    `begin
  try
    try RaiseException(erCustomError, 'again') except RaiseLastException end
  except WriteLn(ExceptionParam) end;
end.`,
    "again"
  ],
  [
    "exception-procedure",
    "stdlib-exceptionproc",
    `var first: Cardinal;
procedure Fail; begin RaiseException(erCustomError, 'nested') end;
begin
  try RaiseException(erCustomError, 'main') except first := ExceptionProc end;
  try Fail except WriteLn(Ord(ExceptionProc <> first)) end;
end.`,
    "1"
  ],
  [
    "exception-position",
    "stdlib-exceptionpos",
    `var first: Cardinal;
begin
  try RaiseException(erCustomError, 'first') except first := ExceptionPos end;
  try RaiseException(erCustomError, 'next') except WriteLn(Ord(ExceptionPos > first)) end;
end.`,
    "1"
  ],
  [
    "interfaces",
    "stdlib-iunknown stdlib-iinterface stdlib-idispatch",
    `var a: IUnknown; b: IInterface; c: IDispatch;
begin
  a := nil; b := nil; c := nil; WriteLn(Ord(a = nil), Ord(b = nil), Ord(c = nil));
end.`,
    "111"
  ],
  [
    "null-dispatch",
    "stdlib-idispatchinvoke",
    `var d: IDispatch; v: Variant;
begin
  d := nil; try v := IDispatchInvoke(d, False, 'Name', []) except WriteLn('null dispatch') end;
end.`,
    "null dispatch"
  ]
];

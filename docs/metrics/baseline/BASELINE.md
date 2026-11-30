FileManager — Code Quality Baseline
1. Purpose and scope
This baseline records the structural quality of the application before the larger refactoring iterations. It was collected after the file-operation refactoring and introduction of continuous integration. It is not a measurement of the untouched upstream project.
- Repository: hash-gdel/FileManager
- Expected application revision: 6127d073be3693feae7d1f0b466b2f75459862a0 (verify against the commit actually analyzed)
- Analysis tool: CK (record its exact Git revision using git -C ~/Documents/ck rev-parse HEAD)
- Input: production Java sources (src/main/java) and runtime dependencies; tests excluded.
- Raw reports: class.csv and method.csv in this directory.
2. Measurement conventions
Metric	Interpretation
LOC	CK's reported lines of code; not physical file length.
WMC	CK's cumulative cyclomatic complexity for a class.
CC	CK's method-level wmc column, representing cyclomatic complexity.
CBO	CK's cbo coupling metric, not cboModified.
LCOM	CK's raw lack-of-cohesion metric.
LCOM*	CK's normalized lack-of-cohesion metric; higher generally indicates lower cohesion.
RFC	CK's response-for-a-class metric.
DIT / NOC	CK's inheritance depth and number of children.


Use the same tool revision, configuration, source scope and metric definitions in all later measurements. Class-level LOC may overlap with nested-type LOC; summing those rows is not a reliable physical project LOC count. LCOM* is not LCOM4; LCOM4 and package instability are not included in these reports. Cohesion values for stateless utilities, interfaces and anonymous classes require particular care. Metrics indicate candidates for investigation, not proven design violations.
3. Baseline summary
Indicator	Value
Java files represented in reports	33
Type records	69
Regular classes	32
Named inner classes	3
Anonymous classes	33
Interfaces	1
Method records excluding constructors	346
Constructor records	34
Total method and constructor records	380
Mean method/constructor CC	1.7395
Median method/constructor CC	1
Maximum method/constructor CC	20
Total WMC across all type records	661
Records with CC >= 10	3
Records with LOC >= 50	5
Records with LOC >= 100	2


The CC and size thresholds are screening heuristics chosen for this analysis, not mandatory course limits. Interface declarations and trivial callbacks are included in the raw method counts.
4. Selected class metrics
Class	LOC	Methods (CK)	WMC	CBO	LCOM	LCOM*	RFC	DIT	NOC
ExplorerController	660	38	76	13	151	0.911	136	1	0
ExplorerView	447	25	35	13	218	0.927	55	2	1
DatabasesUtil	338	30	63	2	311	0.838	75	1	0
SQLiteManage	209	13	35	2	0	0.538	25	1	0
ExplorerModel	184	24	34	5	136	0.888	27	1	0
ItemController	178	11	17	9	0	0.568	40	1	0
Item	164	13	22	6	48	0.862	37	5	1
FileSystemUtil	100	8	21	1	28	0.000	20	1	0
ItemModel	93	22	23	3	29	0.875	18	1	0
WrapLayout	98	6	21	3	0	0.595	16	2	0


Named inner and anonymous classes are separate CK records. For example, ExplorerController$MouseHandlerClass has WMC 45, LOC 129, CBO 7, RFC 45 and LCOM* 0.872. Do not attribute those values to the enclosing class's individual record.
5. Method hotspots
Class	Method	Start line	LOC	CC
ExplorerView	initView	107	235	1
ExplorerController	initController	81	122	1
Item	initUI	44	88	6
ExplorerController$MouseHandlerClass	keyTyped	929	54	20
WrapLayout	preferredLayoutSize	27	50	8
DatabasesUtil	loadTagsData	65	42	7
ExplorerModel$CompareItems	compare	215	23	11
ExplorerController$MouseHandlerClass	mouseDragged	855	31	10


A method can be very long while having low cyclomatic complexity (e.g. initialization and listener registration). Length and complexity must therefore be assessed independently.
6. Prioritized investigation
Target	Evidence	Candidate improvement
ExplorerController	Highest WMC/RFC, high coupling and low cohesion	Extract Method; Extract Class for navigation, selection or event handling after inspection
ExplorerView	Highest LCOM*, high CBO, initView LOC 235, 20 public fields	Extract Method; encapsulate UI state; separate component construction
DatabasesUtil	WMC 63, 30 static methods, LCOM* 0.838; repeated tag map updates identified in source	Remove duplication first; later separate persistence, tag and favorite responsibilities
ExplorerModel and ItemModel	High LCOM*; eight public fields each (including possible constants)	Review cohesion and encapsulate mutable state where appropriate
MouseHandlerClass	keyTyped CC 20, mouseDragged CC 10	Simplify conditionals; consider Command only if justified
SQLiteManage	WMC 35, 14 try/catch constructs in class report	Inspect JDBC resource lifecycle and repeated persistence logic
FileSystemUtil	Existing copying behavior and file safety concerns	Extend regression tests; handle unsafe operations separately


These are investigation priorities, not a claim that every proposed pattern is necessary. Do not classify public constants as information-hiding violations without inspecting their use, or deep Swing inheritance as an LSP violation without checking behavior.
7. Acceptance and comparison plan
- Preserve passing automated regression tests and verify the build with mvn clean verify.
- Keep each change focused and document its motivation and effect.
- Repeat CK with the same settings at major milestones and at the end.
- Compare maximum method CC, count of long/complex methods, class-level WMC, CBO and cohesion of relevant classes, including extracted replacement classes.
- Evaluate functionality and maintainability alongside metrics; total WMC or class count need not decrease after extraction.
- Collect LCOM4, package instability and other course metrics separately if required.
No production source code changes are required for this measurement iteration.
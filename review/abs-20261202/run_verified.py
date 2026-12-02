"""Run positive ABS checks and require clean child-process completion too."""
from pathlib import Path
import argparse,os,subprocess,shutil,json,time
p=argparse.ArgumentParser()
p.add_argument('repository',type=Path)
p.add_argument('--mode',choices=['single','repeat','full'],default='full')
p.add_argument('--gradle',type=Path)
a=p.parse_args();repo=a.repository.resolve();root=Path(__file__).resolve().parent
java_home=Path(os.environ['JAVA_HOME']).resolve() if os.environ.get('JAVA_HOME') else Path(shutil.which('java')).resolve().parents[1]
real_java=java_home/'bin/java'
version=subprocess.check_output([str(real_java),'-version'],stderr=subprocess.STDOUT,text=True)
if 'version "25' not in version:raise SystemExit('Use JDK 25 via JAVA_HOME. Found: '+version.splitlines()[0])
observed=root/'replay_observations'/str(time.time_ns());observed.mkdir(parents=True)
bin_dir=observed/'bin';bin_dir.mkdir()
wrapper=bin_dir/'java'
wrapper.write_text('''#!/usr/bin/env python3
import os,sys,time,subprocess,threading,signal,json
from pathlib import Path
real=os.environ['ABS_REAL_JAVA']
if '-Dabs.terminateOnException=true' not in sys.argv[1:]:os.execv(real,[real,*sys.argv[1:]])
d=Path(os.environ['ABS_JAVA_AUDIT'])/str(time.time_ns());d.mkdir()
p=subprocess.Popen([real,*sys.argv[1:]],stdout=subprocess.PIPE,stderr=subprocess.STDOUT,start_new_session=True)
started=time.monotonic()
def timeout():
 time.sleep(90)
 if p.poll() is None:
  (d/'timeout.txt').write_text('90-second bound exceeded; this is a failure, not a pass')
  os.killpg(p.pid,signal.SIGTERM)
  try:p.wait(timeout=3)
  except subprocess.TimeoutExpired:os.killpg(p.pid,signal.SIGKILL)
threading.Thread(target=timeout,daemon=True).start()
with (d/'stdout.log').open('wb') as f:
 while b:=p.stdout.read(4096):
  f.write(b);f.flush();sys.stdout.buffer.write(b);sys.stdout.buffer.flush()
rc=p.wait();(d/'result.json').write_text(json.dumps({'exit_code':rc,'seconds':time.monotonic()-started}))
raise SystemExit(rc if rc>=0 else 128-rc)
''');wrapper.chmod(0o755)
env=os.environ.copy();env.update(JAVA_HOME=str(java_home),ABS_REAL_JAVA=str(real_java),ABS_JAVA_AUDIT=str(observed),PATH=str(bin_dir)+os.pathsep+env['PATH'])
base=['--no-daemon','--max-workers=2','--init-script',str(root/'review-harness.gradle'),':frontend:test']
filters={
 'single':['org.abs_models.backend.erlang.AwaitJavaThousandDiagnosticTest.time_advance_multiple_await2'],
 'repeat':['org.abs_models.backend.erlang.AwaitJavaThousandStressTest.time_advance_multiple_await2'],
 'full':['org.abs_models.frontend.*','org.abs_models.backend.java.lib.WeakValueHashMapTest','org.abs_models.backend.maude.MaudeBuiltinMaxTest','org.abs_models.backend.common.AwaitGuardTests','org.abs_models.backend.erlang.AwaitMaudeRegressionTest','org.abs_models.backend.erlang.AwaitJavaTimeRegressionTest','org.abs_models.backend.erlang.AwaitTimeRegressionTest','org.abs_models.backend.erlang.AwaitConcurrencyRegressionTest']}
command=[str(a.gradle.resolve()) if a.gradle else str(repo/'gradlew'),*base]
for f in filters[a.mode]:command+=['--tests',f]
# Erlang resources are built by normal Gradle dependencies; no source checks are skipped.
with (observed/'gradle.log').open('w') as f:rc=subprocess.call(command,cwd=repo,env=env,stdout=f,stderr=subprocess.STDOUT)
rows=[]
for d in sorted(observed.iterdir()):
 if not d.is_dir() or d.name=='bin':continue
 result=d/'result.json'
 if not result.exists():raise SystemExit('FAIL: child did not record an exit: '+str(d))
 row=json.loads(result.read_text());output=(d/'stdout.log').read_text()
 if row['exit_code']!=0 or '__ABS_TESTRESULT=true' not in output or 'Exception in thread' in output or (d/'timeout.txt').exists():raise SystemExit('FAIL: incorrect/incomplete Java child: '+str(d))
 rows.append(row)
expected={'single':1,'repeat':30}.get(a.mode)
if expected is not None and len(rows)!=expected:raise SystemExit('Unexpected number of observed Java children')
(observed/'audit.json').write_text(json.dumps({'gradle_exit':rc,'mode':a.mode,'java_children_checked':len(rows),'all_correct_and_exit_zero':rc==0,'children':rows},indent=2))
print('Gradle exit:',rc,'; verified positive Java child exits:',len(rows),'; evidence:',observed)
raise SystemExit(rc)

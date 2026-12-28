import { spawnSync } from 'node:child_process';
import { createHash, randomBytes } from 'node:crypto';
import { copyFileSync, cpSync, existsSync, mkdirSync, mkdtempSync, readFileSync, readdirSync, unlinkSync, writeFileSync } from 'node:fs';
import { join } from 'node:path';
import { fileURLToPath } from 'node:url';

process.chdir(fileURLToPath(new URL('.', import.meta.url)));
const helper = process.argv.includes('--inicio');
const source = helper ? 'inicio' : '.';
const output = helper ? 'InicioBrisa.apk' : 'Brisa.apk';
const env = process.env;
const { BRISA_KEYSTORE_B64: key, BRISA_PASSWORD: pass } = env;
delete env.BRISA_KEYSTORE_B64;
delete env.BRISA_PASSWORD;
const suffix = process.platform === 'win32' ? '.exe' : '';
const sdk = env.ANDROID_HOME || env.ANDROID_SDK_ROOT || 'sdk';
const bt = env.BRISA_TOOLS || join(sdk, 'build-tools', '35.0.0');
const android = env.BRISA_ANDROID_JAR || join(sdk, 'platforms', 'android-35', 'android.jar');
const program = name => env.JAVA_HOME ? join(env.JAVA_HOME, 'bin', name + suffix) : name;
function run(tool, args, secret = null) {
  const result = spawnSync(tool, args, { stdio: 'inherit', shell: false,
    env: secret ? { ...env, BRISA_PASS: secret } : env });
  if (result.error) throw result.error;
  if (result.status !== 0) throw new Error('El comando falló. Revisá la salida de ' + tool);
}
const java = (...args) => run(program('java'), ['-Djava.awt.headless=true', ...args]);
const javac = (...args) => run(program('javac'), ['-encoding','UTF-8', ...args]);
mkdirSync('out', {recursive:true});
const folder = mkdtempSync(join('out','work-'));
const w = (...paths) => join(folder, ...paths);
for (const dir of ['classes','tools','res/values','src','dex']) mkdirSync(w(dir), {recursive:true});
const files = dir => readdirSync(dir, {withFileTypes:true}).flatMap(entry => {
  const path = join(dir,entry.name);
  return entry.isDirectory() ? files(path) : [path];
});
const tools = w('tools');
cpSync(join(source,'res'),w('res'),{recursive:true});
if (helper) {
  javac('-d',tools,'tools/Art.java','inicio/tests/TestGate.java','inicio/src/Gate.java');
  java('-ea','-cp',tools,'cr.brisa.inicio.TestGate');
  java('-cp',tools,'Art',w('res'),'inicio');
} else {
  javac('-d',tools,'tools/Art.java','tools/Check.java','tools/Preview.java','src/Model.java','src/Design.java');
  java('-ea','-cp',tools,'cr.brisa.tv.Check');
  java('-cp',tools,'Art',w('res'));
  java('-cp',tools,'cr.brisa.tv.Preview',w('res/drawable-nodpi/valle.jpg'),'out');
}
if (process.argv.includes('--preview')) process.exit(0);
if (!existsSync(android)) throw new Error('Falta la plataforma del SDK. Se esperaba ' + android);
const aapt = join(bt,'aapt2' + suffix);
run(aapt,['compile','--dir',w('res'),'-o',w('res.zip')]);
run(aapt,['link','-I',android,'--manifest',join(source,'AndroidManifest.xml'),'--java',w('src'),
  '-o',w('base.apk'),w('res.zip')]);
javac('--release','8','-cp',android,'-d',w('classes'),...files(join(source,'src')).filter(f=>f.endsWith('.java')),...files(w('src')));
java('-cp',join(bt,'lib/d8.jar'),'com.android.tools.r8.D8','--min-api','26','--release','--lib',android,
  '--output',w('dex'),...files(w('classes')));
run(program('jar'),['uf',w('base.apk'),'-C',w('dex'),'classes.dex']);
run(join(bt,'zipalign' + suffix),['-f','4',w('base.apk'),w('aligned.apk')]);
const store = w('signing.p12');
const signer = join(bt,'lib/apksigner.jar');
const apk = w('signed.apk');
if (!!key !== !!pass) throw new Error('Configurá ambos secretos de firma o ninguno.');
const password = pass || randomBytes(24).toString('hex');
try {
  if (key) writeFileSync(store,Buffer.from(key,'base64'),{mode:0o600,flag:'wx'});
  else {
    console.log('Firma de prueba efímera. Una compilación nueva tendrá otra firma.');
    run(program('keytool'),['-genkeypair','-keystore',store,'-storetype','PKCS12','-storepass:env','BRISA_PASS',
      '-alias','brisa','-keyalg','RSA','-keysize','2048','-validity','10000','-dname','CN=Brisa TV Demo','-noprompt'],password);
  }
  run(program('java'),['-jar',signer,'sign','--ks',store,'--ks-key-alias','brisa','--ks-pass','env:BRISA_PASS',
    '--key-pass','env:BRISA_PASS','--out',apk,w('aligned.apk')],password);
} finally { if (existsSync(store)) unlinkSync(store); }
java('-jar',signer,'verify','--verbose','--print-certs',apk);
run(join(bt,'zipalign' + suffix),['-c','4',apk]);
run(aapt,['dump','badging',apk]);
const bytes = readFileSync(apk);
const hash = createHash('sha256').update(bytes).digest('hex');
copyFileSync(apk,join('out',output));
writeFileSync(join('out',output+'.sha256'),hash + '  ' + output + '\n');
console.log('APK verificado. ' + bytes.length + ' bytes. SHA-256 ' + hash);

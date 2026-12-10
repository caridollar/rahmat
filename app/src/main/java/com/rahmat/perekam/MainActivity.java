package com.rahmat.perekam;

<!doctype html>
<html lang="id">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>Perekam Suara Sederhana</title>
<style>
*{box-sizing:border-box}body{margin:0;padding:20px;background:#101827;color:#f4f7fb;font-family:Arial,sans-serif}
main{max-width:520px;margin:auto}h1{font-size:26px}.panel{background:#1d2a3d;border:1px solid #34445c;border-radius:16px;padding:18px;margin-top:16px}
#status{font-size:18px;font-weight:bold}#timer{font-size:34px;margin:14px 0;font-variant-numeric:tabular-nums}
.buttons{display:grid;grid-template-columns:1fr 1fr;gap:10px}button{min-height:52px;border:0;border-radius:12px;padding:12px;color:white;font-size:16px;font-weight:bold}
button:disabled{opacity:.4}#start{background:#16834b}#pause{background:#9a6500}#stop{background:#b8323e}#play{background:#315fbd}#download{background:#6542a5}#new{background:#46566c}.wide{grid-column:1/-1}
p,li{line-height:1.5}p{color:#d2dbea}li{margin:8px 0}audio{width:100%;margin-top:14px}button:focus-visible{outline:3px solid #ffd166;outline-offset:3px}
</style>
</head>
<body>
<main>
<h1>Perekam Suara</h1>
<p>Aplikasi perekam sederhana. Tekan Mulai Rekam, lalu izinkan akses mikrofon.</p>
<section class="panel" aria-label="Kontrol perekam">
<div id="status" role="status" aria-live="polite">Status: Siap merekam</div>
<div id="timer" aria-label="Durasi rekaman">00:00</div>
<div class="buttons">
<button id="start">Mulai Rekam</button>
<button id="pause" disabled>Jeda</button>
<button id="stop" disabled>Berhenti</button>
<button id="play" disabled>Putar Rekaman</button>
<button id="download" class="wide" disabled>Unduh Rekaman</button>
<button id="new" class="wide" disabled>Rekaman Baru</button>
</div>
<audio id="player" controls hidden aria-label="Pemutar hasil rekaman"></audio>
<p id="message">Belum ada rekaman.</p>
</section>
<section class="panel">
<h2>Fitur aplikasi</h2>
<ul>
<li>Merekam suara melalui mikrofon.</li>
<li>Menjeda dan melanjutkan rekaman.</li>
<li>Menghentikan rekaman.</li>
<li>Memutar hasil rekaman.</li>
<li>Mengunduh hasil rekaman ke perangkat.</li>
<li>Menampilkan durasi rekaman dan status yang dibaca pembaca layar.</li>
</ul>
<p>Catatan: izin mikrofon harus diberikan. Browser biasanya membutuhkan halaman HTTPS atau localhost untuk mengakses mikrofon. Membuka HTML langsung dari penyimpanan mungkin tidak didukung browser tertentu.</p>
</section>
</main>
<script>
(()=>{
const el=id=>document.getElementById(id);
const start=el('start'),pause=el('pause'),stop=el('stop'),play=el('play'),download=el('download'),fresh=el('new');
const status=el('status'),message=el('message'),timer=el('timer'),player=el('player');
let recorder=null,stream=null,chunks=[],blob=null,url=null,startAt=0,elapsed=0,tick=null;
function say(t){status.textContent='Status: '+t;message.textContent=t}
function clock(ms){let n=Math.floor(ms/1000);return String(Math.floor(n/60)).padStart(2,'0')+':'+String(n%60).padStart(2,'0')}
function update(){timer.textContent=clock(elapsed+(recorder&&recorder.state==='recording'?Date.now()-startAt:0))}
function controls(recording,paused){
start.disabled=recording||paused;pause.disabled=!recording&&!paused;pause.textContent=paused?'Lanjutkan':'Jeda';
stop.disabled=!recording&&!paused;play.disabled=!blob;download.disabled=!blob;fresh.disabled=!blob&&!recording&&!paused;
}
async function begin(){
if(!navigator.mediaDevices?.getUserMedia||!window.MediaRecorder){say('Browser ini belum mendukung perekaman suara.');return}
try{
stream=await navigator.mediaDevices.getUserMedia({audio:true});chunks=[];blob=null;
if(url)URL.revokeObjectURL(url);url=null;player.pause();player.removeAttribute('src');player.hidden=true;
recorder=new MediaRecorder(stream);
recorder.ondataavailable=e=>{if(e.data&&e.data.size)chunks.push(e.data)};
recorder.onstop=()=>{
blob=new Blob(chunks,{type:recorder.mimeType||'audio/webm'});url=URL.createObjectURL(blob);
player.src=url;player.hidden=false;stream.getTracks().forEach(t=>t.stop());stream=null;
controls(false,false);say('Rekaman selesai. Kamu bisa memutar atau mengunduhnya.');
};
elapsed=0;startAt=Date.now();recorder.start();tick=setInterval(update,500);controls(true,false);say('Sedang merekam.');
}catch(e){say(e.name==='NotAllowedError'?'Izin mikrofon ditolak. Izinkan mikrofon lalu coba lagi.':'Mikrofon tidak dapat digunakan. Periksa izin browser.')}
}
function togglePause(){
if(!recorder)return;
if(recorder.state==='recording'){elapsed+=Date.now()-startAt;recorder.pause();clearInterval(tick);update();controls(false,true);say('Rekaman dijeda.')}
else if(recorder.state==='paused'){startAt=Date.now();recorder.resume();tick=setInterval(update,500);controls(true,false);say('Rekaman dilanjutkan.')}
}
function end(){
if(recorder&&(recorder.state==='recording'||recorder.state==='paused')){
if(recorder.state==='recording')elapsed+=Date.now()-startAt;
clearInterval(tick);update();recorder.stop();controls(false,true);say('Menyelesaikan rekaman.');
}}
function reset(){
if(url)URL.revokeObjectURL(url);url=null;blob=null;chunks=[];player.pause();player.removeAttribute('src');player.load();player.hidden=true;
elapsed=0;timer.textContent='00:00';controls(false,false);fresh.disabled=true;say('Siap merekam rekaman baru.');
}
start.addEventListener('click',begin);pause.addEventListener('click',togglePause);stop.addEventListener('click',end);
play.addEventListener('click',()=>{if(url){player.hidden=false;player.play().catch(()=>say('Gunakan tombol putar pada pemutar audio.'))}});
download.addEventListener('click',()=>{
if(!blob||!url)return;let a=document.createElement('a');a.href=url;a.download='rekaman-suara.webm';
document.body.appendChild(a);a.click();a.remove();say('Unduhan rekaman dimulai.');
});
fresh.addEventListener('click',reset);controls(false,false);
})();
</script>
</body>
</html>
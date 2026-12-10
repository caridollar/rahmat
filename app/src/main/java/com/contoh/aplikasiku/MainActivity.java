package com.contoh.aplikasiku;

```html
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Kurir Kekaisaran - Audio Game</title>
    <style>
        body {
            background-color: #1a0f0a;
            color: #f4e4bc;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            height: 100vh;
            margin: 0;
            text-align: center;
            padding: 20px;
            box-sizing: border-box;
        }
        h1 {
            color: #d4af37;
            text-shadow: 2px 2px 4px #000;
            margin-bottom: 10px;
        }
        #status-bar {
            background: #2c1810;
            border: 2px solid #d4af37;
            padding: 15px 30px;
            border-radius: 8px;
            margin-bottom: 20px;
            font-size: 1.2rem;
            display: flex;
            gap: 20px;
        }
        #story-box {
            background: #2c1810;
            border: 1px solid #8b5a2b;
            padding: 25px;
            border-radius: 8px;
            max-width: 600px;
            min-height: 120px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 1.1rem;
            line-height: 1.6;
            margin-bottom: 25px;
        }
        #controls {
            display: flex;
            flex-wrap: wrap;
            gap: 15px;
            justify-content: center;
            max-width: 600px;
        }
        button {
            background-color: #8b0000;
            color: #f4e4bc;
            border: 2px solid #d4af37;
            padding: 15px 25px;
            font-size: 1rem;
            font-weight: bold;
            border-radius: 6px;
            cursor: pointer;
            transition: background 0.2s;
        }
        button:hover, button:focus {
            background-color: #b22222;
            outline: 3px solid #fff;
        }
        .hint {
            margin-top: 20px;
            font-size: 0.9rem;
            color: #aaa;
        }
    </style>
</head>
<body>

    <h1>馃彯 Kurir Kekaisaran (鐨囧淇′娇) 馃彯</h1>

    <div id="status-bar" aria-live="polite">
        <span>馃挵 Koin Perak: <strong id="money">50</strong></span>
        <span>鈿� Stamina: <strong id="stamina">100</strong>%</span>
        <span>馃摐 Reputasi: <strong id="reputation">Pemula</strong></span>
    </div>

    <div id="story-box" role="region" aria-live="assertive">
        Tekan tombol "Mulai Tugas" di bawah atau tekan Spasi untuk memulai perjalananmu sebagai kurir pos Kekaisaran.
    </div>

    <div id="controls">
        <button id="start-btn" onclick="startGame()">Mulai Tugas (Spasi)</button>
    </div>

    <div class="hint">
        Gunakan tombol angka (1, 2, 3) pada keyboard atau klik tombol untuk memilih tindakan. Pastikan suara perangkat aktif.
    </div>

    <script>
        // --- SISTEM AUDIO (WEB AUDIO API & SPEECH SYNTHESIS) ---
        const audioCtx = new (window.AudioContext || window.webkitAudioContext)();
        const synth = window.speechSynthesis;

        // Fungsi untuk membacakan teks (Text-to-Speech Bahasa Indonesia)
        function speak(text, callback) {
            synth.cancel(); // Hentikan suara sebelumnya
            const utterance = new SpeechSynthesisUtterance(text);
            utterance.lang = 'id-ID';
            utterance.rate = 1.05;
            utterance.pitch = 0.95;
            if (callback) {
                utterance.onend = callback;
            }
            synth.speak(utterance);
        }

        // Efek suara sintetis sederhana tanpa perlu file mp3 eksternal
        function playSound(type) {
            if (audioCtx.state === 'suspended') audioCtx.resume();
            const osc = audioCtx.createOscillator();
            const gain = audioCtx.createGain();
            osc.connect(gain);
            gain.connect(audioCtx.destination);

            const now = audioCtx.currentTime;

            if (type === 'gong') {
                // Suara Gong Oriental
                osc.type = 'sine';
                osc.frequency.setValueAtTime(110, now);
                osc.frequency.exponentialRampToValueAtTime(55, now + 2.5);
                gain.gain.setValueAtTime(0.8, now);
                gain.gain.exponentialRampToValueAtTime(0.01, now + 2.5);
                osc.start(now);
                osc.stop(now + 2.5);
            } else if (type === 'coin') {
                // Suara Koin Emas/Perak
                osc.type = 'triangle';
                osc.frequency.setValueAtTime(1200, now);
                osc.frequency.setValueAtTime(1600, now + 0.1);
                gain.gain.setValueAtTime(0.4, now);
                gain.gain.exponentialRampToValueAtTime(0.01, now + 0.4);
                osc.start(now);
                osc.stop(now + 0.4);
            } else if (type === 'horse') {
                // Suara Derap Kuda Sederhana
                osc.type = 'sawtooth';
                osc.frequency.setValueAtTime(80, now);
                gain.gain.setValueAtTime(0.3, now);
                gain.gain.exponentialRampToValueAtTime(0.01, now + 0.15);
                osc.start(now);
                osc.stop(now + 0.15);
            } else if (type === 'danger') {
                // Suara Peringatan / Bahaya
                osc.type = 'sawtooth';
                osc.frequency.setValueAtTime(150, now);
                osc.frequency.linearRampToValueAtTime(90, now + 0.6);
                gain.gain.setValueAtTime(0.5, now);
                gain.gain.exponentialRampToValueAtTime(0.01, now + 0.6);
                osc.start(now);
                osc.stop(now + 0.6);
            }
        }

        // --- STATUS PEMAIN ---
        let state = {
            money: 50,
            stamina: 100,
            deliveries: 0,
            isPlaying: false
        };

        const storyBox = document.getElementById('story-box');
        const controls = document.getElementById('controls');

        function updateUI() {
            document.getElementById('money').innerText = state.money;
            document.getElementById('stamina').innerText = state.stamina;
            let rep = "Pemula";
            if (state.deliveries >= 3) rep = "Kurir Istana";
            if (state.deliveries >= 7) rep = "Utusan Kepercayaan Kaisar";
            document.getElementById('reputation').innerText = rep;
        }

        function setScene(text, options) {
            storyBox.innerText = text;
            controls.innerHTML = '';

            let fullSpeech = text + ". Pilihan tindakan: ";

            options.forEach((opt, index) => {
                const btn = document.createElement('button');
                btn.innerText = `[${index + 1}] ${opt.label}`;
                btn.onclick = opt.action;
                controls.appendChild(btn);
                fullSpeech += `Tekan ${index + 1} untuk ${opt.label}. `;
            });

            speak(fullSpeech);
        }

        // --- ALUR PERMAINAN & TUGAS ---
        function startGame() {
            state = { money: 50, stamina: 100, deliveries: 0, isPlaying: true };
            updateUI();
            playSound('gong');
            setTimeout(() => {
                mainHub();
            }, 800);
        }

        function mainHub() {
            if (state.stamina <= 0) {
                gameOver("Kamu kelelahan di tengah jalan dan pingsan. Tugas kekaisaran gagal.");
                return;
            }

            const text = "Kamu berada di Pos Kurir Ibu Kota Chang'an. Lonceng istana berbunyi. Apa tugas yang ingin kamu ambil sekarang?";
            const options = [
                { label: "Antar Gulungan Rahasia Kaisar (Bayaran Tinggi)", action: () => questEmperor() },
                { label: "Antar Surat Jenderal Perang ke Tembok Besar", action: () => questGeneral() },
                { label: "Tugas Sampingan: Beli Teh & Obat di Pasar", action: () => sideQuestMarket() },
                { label: "Istirahat di Kedai Teh (Pulihkan Stamina -15 Koin)", action: () => restAtInn() }
            ];
            setScene(text, options);
        }

        // TUGAS 1: SURAT KAISAR
        function questEmperor() {
            playSound('horse');
            const text = "Kasim Istana menyerahkan gulungan sutra emas berstempel naga. Surat ini harus sampai ke Gubernur Provinsi Selatan sebelum malam. Di tengah hutan bambu, kamu mendengar suara langkah kaki penyamun!";
            const options = [
                { 
                    label: "Pacu kuda secepat kilat menerobos kepungan (-30 Stamina)", 
                    action: () => {
                        state.stamina -= 30;
                        state.money += 100;
                        state.deliveries += 1;
                        updateUI();
                        playSound('coin');
                        setScene("Berhasil! Kudamu melesat bagai angin. Gubernur sangat puas dan memberimu 100 Koin Perak.", [
                            { label: "Kembali ke Pos Chang'an", action: mainHub }
                        ]);
                    }
                },
                { 
                    label: "Sembunyi di balik rumpun bambu lebat (-15 Stamina)", 
                    action: () => {
                        state.stamina -= 15;
                        state.money += 80;
                        state.deliveries += 1;
                        updateUI();
                        playSound('coin');
                        setScene("Penyamun lewat tanpa menyadarimu. Kamu tiba sedikit terlambat namun surat tetap utuh. Kamu mendapat 80 Koin Perak.", [
                            { label: "Kembali ke Pos Chang'an", action: mainHub }
                        ]);
                    }
                }
            ];
            setScene(text, options);
        }

        // TUGAS 2: SURAT JENDERAL
        function questGeneral() {
            playSound('horse');
            const text = "Angin dingin bertiup kencang menuju perbatasan utara. Kamu membawa peta strategi untuk Jenderal Li. Namun, jembatan kayu di atas jurang terlihat rapuh.";
            const options = [
                { 
                    label: "Menyeberang perlahan sambil menuntun kuda (-20 Stamina)", 
                    action: () => {
                        state.stamina -= 20;
                        state.money += 75;
                        state.deliveries += 1;
                        updateUI();
                        playSound('coin');
                        setScene("Jembatan berderit keras, tapi kamu selamat sampai seberang. Jenderal Li memberimu hadiah 75 Koin Perak.", [
                            { label: "Kembali ke Pos Chang'an", action: mainHub }
                        ]);
                    }
                },
                { 
                    label: "Memutar lewat jalur pegunungan berbatu (-40 Stamina)", 
                    action: () => {
                        state.stamina -= 40;
                        state.money += 90;
                        state.deliveries += 1;
                        updateUI();
                        playSound('coin');
                        setScene("Perjalanan sangat melelahkan, tetapi jalur ini aman. Jenderal Li menghargai kehati-hatianmu dan memberi 90 Koin Perak.", [
                            { label: "Kembali ke Pos Chang'an", action: mainHub }
                        ]);
                    }
                }
            ];
            setScene(text, options);
        }

        // TUGAS SAMPINGAN: PASAR
        function sideQuestMarket() {
            const text = "Seorang tabib istana memintamu mengambilkan akar ginseng langka di pasar malam sebelum gerbang kota ditutup. Kerumunan sangat padat.";
            const options = [
                { 
                    label: "Beli ginseng dari pedagang resmi (-20 Koin, +10 Stamina)", 
                    action: () => {
                        if (state.money < 20) {
                            playSound('danger');
                            setScene("Uangmu tidak cukup untuk membeli ginseng!", [
                                { label: "Kembali ke Pos Chang'an", action: mainHub }
                            ]);
                            return;
                        }
                        state.money -= 20;
                        state.money += 55; // Imbalan dari tabib
                        state.deliveries += 1;
                        updateUI();
                        playSound('coin');
                        setScene("Tabib istana sangat berterima kasih atas ginseng berkualitas tinggi ini. Kamu mendapat imbalan bersih 35 Koin Perak.", [
                            { label: "Kembali ke Pos Chang'an", action: mainHub }
                        ]);
                    }
                },
                { 
                    label: "Batalkan tugas dan kembali", 
                    action: mainHub 
                }
            ];
            setScene(text, options);
        }

        // ISTIRAHAT
        function restAtInn() {
            if (state.money < 15) {
                playSound('danger');
                setScene("Pemilik kedai menggeleng. Koin perakmu tidak cukup untuk memesan kamar dan teh hangat.", [
                    { label: "Kembali ke Pos Chang'an", action: mainHub }
                ]);
                return;
            }
            state.money -= 15;
            state.stamina = Math.min(100, state.stamina + 50);
            updateUI();
            playSound('gong');
            setScene("Kamu meminum teh melati hangat dan tidur nyenyak. Staminamu pulih sebesar 50 persen.", [
                { label: "Lanjutkan Bertugas", action: mainHub }
            ]);
        }

        function gameOver(reason) {
            state.isPlaying = false;
            playSound('danger');
            const text = `Permainan Berakhir. ${reason} Total kekayaan akhirmu adalah ${state.money} Koin Perak.`;
            setScene(text, [
                { label: "Mulai Ulang Permainan", action: startGame }
            ]);
        }

        // --- KONTROL KEYBOARD UNTUK AKSESIBILITAS ---
        document.addEventListener('keydown', (e) => {
            if (e.code === 'Space' && !state.isPlaying) {
                e.preventDefault();
                startGame();
            } else if (['1', '2', '3', '4'].includes(e.key)) {
                const index = parseInt(e.key) - 1;
                const buttons = controls.querySelectorAll('button');
                if (buttons[index]) {
                    buttons[index].click();
                }
            }
        });
    </script>
</body>
</html>

```
### Fitur Utama Script Audio Game Ini:
 1. **Narasi Suara Otomatis (Text-to-Speech):** Menggunakan Web Speech API berbahasa Indonesia untuk membacakan setiap alur cerita, kondisi perjalanan, serta pilihan tombol secara otomatis sehingga bisa dimainkan tanpa harus melihat layar.
 2. **Efek Suara Tanpa File Eksternal:** Menggunakan Web Audio API untuk menghasilkan efek suara gong kekaisaran, denting koin perak, derap langkah kuda, dan peringatan bahaya secara langsung dari browser.
 3. **Kontrol Aksesibel (Keyboard & Klik):** Pemain cukup menekan tombol angka **1, 2, 3, atau 4** di keyboard sesuai instruksi suara, atau menekan **Spasi** untuk memulai permainan.
 4. **Mekanik Tugas & Ekonomi:**
   * **Tugas Utama:** Mengantar surat rahasia Kaisar dan peta strategi Jenderal dengan risiko rintangan (penyamun, jembatan rapuh) yang menguras stamina namun berhadiah banyak koin.
   * **Tugas Sampingan & Manajemen:** Mengambil pesanan tabib di pasar dan beristirahat di kedai teh untuk memulihkan stamina menggunakan koin hasil jerih payah.
**Cara Menjalankan:**
Salin kode di atas, simpan menjadi file bernama kurir-kekaisaran.html, lalu buka file tersebut menggunakan browser (Google Chrome atau Microsoft Edge sangat disarankan karena dukungan suara Bahasa Indonesia-nya paling jernih).
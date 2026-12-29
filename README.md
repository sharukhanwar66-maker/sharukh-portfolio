# sharukh-portfolio
Sharukh futurestic personal protofoli

## JARVIS AI Android application

The complete Android source, voice assistant, local phone commands, secure AI backend integration,
settings, and APK build workflow are included in this repository.

- Android setup and backend security guide: [ANDROID_README.md](ANDROID_README.md)
- Debug APK workflow: [.github/workflows/android-build.yml](.github/workflows/android-build.yml)
- Android source: [app/src/main](app/src/main)
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<meta name="theme-color" content="#07090d">
<meta name="description" content="SHARUKH — Independent builder exploring ideas, systems and technology.">
<title>SHARUKH — Digital Portfolio</title>
<style>
:root{--bg:#07090d;--fg:#f4f6fa;--muted:#9299a5;--line:rgba(255,255,255,.13);--mint:#a7f3d0}
*{box-sizing:border-box}html{scroll-behavior:smooth}body{margin:0;background:radial-gradient(ellipse at 78% 12%,#173a383b,transparent 34%),radial-gradient(ellipse at 12% 52%,#29274a33,transparent 32%),var(--bg);color:var(--fg);font-family:Inter,Arial,sans-serif;overflow-x:hidden}
body:before{content:"";position:fixed;inset:0;pointer-events:none;opacity:.15;background-image:radial-gradient(#fff 0.65px,transparent .65px);background-size:23px 23px;z-index:-1}
a{color:inherit;text-decoration:none}.wrap{width:min(1160px,calc(100% - 42px));margin:auto}
header{height:78px;display:flex;align-items:center;justify-content:space-between;border-bottom:1px solid var(--line)}
.logo{font-size:14px;font-weight:800;letter-spacing:.32em}.nav{display:flex;gap:28px;color:var(--muted);font-size:11px;letter-spacing:.13em;text-transform:uppercase}.nav a:hover,.social a:hover{color:var(--mint)}
.hero{min-height:690px;display:flex;align-items:center;position:relative;padding:100px 0}
.orb{position:absolute;width:min(48vw,540px);aspect-ratio:1;right:2%;top:12%;border-radius:50%;background:radial-gradient(circle at 35% 30%,#a7f3d039,#4c8a9230 38%,transparent 70%);filter:blur(2px)}
.orb:after{content:"";position:absolute;inset:12%;border:1px solid #a7f3d02c;border-radius:50%;box-shadow:0 0 100px #a7f3d014,inset 0 0 80px #a7f3d010}
.eyebrow,.kicker{font-size:10px;letter-spacing:.22em;text-transform:uppercase;color:var(--mint)}
.hero h1{font-size:clamp(66px,13vw,150px);line-height:.86;letter-spacing:-.085em;font-weight:500;margin:28px 0;position:relative}.outline{color:transparent;-webkit-text-stroke:1px #f4f6fa9c}
.lead{max-width:590px;color:#b2bac5;font-size:clamp(17px,2vw,21px);line-height:1.7}
.actions{display:flex;align-items:center;gap:22px;flex-wrap:wrap;margin-top:38px}.btn{padding:15px 19px;border:1px solid #a7f3d078;color:var(--mint);font-size:11px;letter-spacing:.13em;text-transform:uppercase;background:#a7f3d00b;transition:.25s}.btn:hover{background:#a7f3d020;transform:translateY(-3px)}.hint{font-size:10px;color:var(--muted);letter-spacing:.1em}
section{padding:86px 0;border-top:1px solid var(--line)}.sectionhead{display:flex;align-items:end;justify-content:space-between;gap:25px;margin-bottom:40px}.sectionhead h2{font-size:clamp(40px,6vw,68px);font-weight:450;letter-spacing:-.065em;margin:14px 0 0}.note{max-width:300px;color:var(--muted);font-size:13px;line-height:1.7}
.project{display:grid;grid-template-columns:80px 1fr 35px;gap:20px;align-items:center;padding:34px 8px;border-top:1px solid var(--line);transition:.25s}.project:last-child{border-bottom:1px solid var(--line)}.project:hover{padding-left:18px;background:linear-gradient(90deg,#a7f3d00d,transparent)}.num{font-size:11px;letter-spacing:.17em;color:#626b77}.project h3{font-size:clamp(27px,4vw,43px);font-weight:450;letter-spacing:-.055em;margin:0 0 9px}.project p{margin:0;color:var(--muted);font-size:14px;line-height:1.6}.arrow{font-size:23px;color:var(--mint);text-align:right}
.about{display:grid;grid-template-columns:1.2fr .8fr;gap:60px}.about p{color:#aeb6c1;font-size:17px;line-height:1.85}.fact{display:flex;justify-content:space-between;border-top:1px solid var(--line);padding:19px 0;color:var(--muted);font-size:13px}.fact strong{color:var(--fg);font-weight:500}
.contact{padding:55px;border:1px solid var(--line);background:linear-gradient(130deg,#a7f3d010,#fff0005);display:flex;align-items:center;justify-content:space-between;gap:25px}.contact h2{font-size:clamp(34px,5vw,58px);font-weight:450;letter-spacing:-.06em;margin:13px 0 0}
footer{padding:28px 0 38px;display:flex;justify-content:space-between;gap:20px;color:#727a86;font-size:10px;letter-spacing:.13em;text-transform:uppercase}.social{display:flex;gap:20px}
.reveal{opacity:0;transform:translateY(20px);transition:.7s}.reveal.show{opacity:1;transform:none}
@media(max-width:680px){.wrap{width:calc(100% - 34px)}header{height:68px}.nav{gap:13px;font-size:9px}.hero{min-height:620px;padding:90px 0}.orb{width:85vw;right:-25%;top:8%;opacity:.75}.sectionhead{display:block}.note{margin-top:18px}.project{grid-template-columns:38px 1fr 20px;gap:12px;padding:27px 2px}.project p{font-size:13px}.about{grid-template-columns:1fr;gap:25px}.contact{padding:28px;display:block}.contact .btn{margin-top:24px}footer{flex-direction:column}.social{gap:18px}}
@media(prefers-reduced-motion:reduce){html{scroll-behavior:auto}.reveal{transition:none}}
</style>
</head>
<body>
<header class="wrap">
  <a class="logo" href="#top">SHARUKH<span style="color:var(--mint)">.</span></a>
  <nav class="nav"><a href="#projects">Projects</a><a href="#about">About</a><a href="#contact">Contact</a></nav>
</header>
<main id="top">
  <div class="wrap hero">
    <div class="orb"></div>
    <div class="reveal">
      <div class="eyebrow">Independent builder · Digital ideas</div>
      <h1>Building<br><span class="outline">what's next.</span></h1>
      <p class="lead">I’m Sharukh. I explore technology, creative systems and ambitious ideas — turning concepts into useful digital experiences.</p>
      <div class="actions"><a class="btn" href="#projects">Explore projects&nbsp; ↗</a><span class="hint">DESIGN · TECHNOLOGY · EXPERIMENTS</span></div>
    </div>
  </div>

  <section id="projects"><div class="wrap">
    <div class="sectionhead reveal"><div><div class="kicker">01 / Selected work</div><h2>Projects<span style="color:var(--mint)">.</span></h2></div><p class="note">A growing collection of experiments, tools and ideas. Select a project to learn more.</p></div>
    <a class="project reveal" href="#masterminder" aria-label="Explore SHARUKH-MASTERMINDER">
      <span class="num">01</span><div><h3>SHARUKH-MASTERMINDER</h3><p>Personal intelligence concept. A focused workspace for ideas, knowledge and everyday productivity.</p></div><span class="arrow">↗</span>
    </a>
    <div class="project reveal" id="masterminder">
      <span class="num">02</span><div><h3>More in development</h3><p>New tools and creative technology projects will appear here as they take shape.</p></div><span class="arrow">✳</span>
    </div>
  </div></section>

  <section id="about"><div class="wrap">
    <div class="sectionhead reveal"><div><div class="kicker">02 / The person behind it</div><h2>About<span style="color:var(--mint)">.</span></h2></div></div>
    <div class="about"><p class="reveal">Curious by nature, builder by choice. This space is where I share what I’m learning, making and exploring. The goal is simple: make ideas real, useful and memorable.</p>
      <div class="reveal"><div class="fact"><span>NAME</span><strong>Sharukh</strong></div><div class="fact"><span>FOCUS</span><strong>Technology & ideas</strong></div><div class="fact"><span>STATUS</span><strong>Building</strong></div></div>
    </div>
  </div></section>

  <section id="contact"><div class="wrap"><div class="contact reveal"><div><div class="kicker">03 / Get in touch</div><h2>Have an idea?<br>Let's connect.</h2></div><a class="btn" href="mailto:hello@example.com">Email me&nbsp; ↗</a></div></div></section>
</main>
<footer class="wrap"><span>© <span id="year"></span> SHARUKH</span><div class="social"><a href="#top">BACK TO TOP ↑</a></div><span>BUILT WITH INTENTION</span></footer>
<script>
document.getElementById('year').textContent = new Date().getFullYear();
const observer = new IntersectionObserver(entries => {
  entries.forEach(entry => { if(entry.isIntersecting){entry.target.classList.add('show');observer.unobserve(entry.target);} });
},{threshold:.12});
document.querySelectorAll('.reveal').forEach(el=>observer.observe(el));
</script>
</body>
</html>

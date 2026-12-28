package com.sergiocunduri.fastplayer.core.ui.companion

/** Shared visual shell for local QR companion pages. Text is supplied by the owning feature. */
fun companionPageStyles(): String = """
        *{box-sizing:border-box}
        :root{color-scheme:dark;font-family:-apple-system,BlinkMacSystemFont,"Segoe UI",sans-serif;color:#f5f7fb;background:#07111b}
        body{margin:0;min-height:100vh;min-height:100svh;padding:48px 24px;background:radial-gradient(ellipse at 50% 0,rgba(105,168,255,.16),transparent 65%);-webkit-font-smoothing:antialiased}
        main{max-width:600px;margin:0 auto}
        .brand{display:flex;align-items:center;gap:11px;font-size:20px;font-weight:750;letter-spacing:-.6px;margin-bottom:42px;color:#f5f7fb}
        .brand-mark{display:grid;place-items:center;width:40px;height:40px;border-radius:12px;color:#f4f8ff;background:linear-gradient(140deg,#436da5,#1d2e46);border:1px solid #69a8ff44;box-shadow:0 4px 20px #5fa4ff26}
        .brand-mark svg{width:28px;height:28px}
        header{margin-bottom:28px}
        .eyebrow{display:inline-flex;align-items:center;gap:7px;font-size:11px;font-weight:700;letter-spacing:1.4px;text-transform:uppercase;color:#8bbcff;margin-bottom:15px}
        .status-dot{height:6px;width:6px;border-radius:50%;background:#69a8ff;box-shadow:0 0 10px #69a8ff88}
        h1{font-size:clamp(28px,5vw,36px);line-height:1.2;letter-spacing:-1.2px;margin:0 0 12px;font-weight:750;overflow-wrap:anywhere;color:#f5f7fb}
        p{font-size:14px;line-height:1.65;color:#bbc6d8;margin:0}
        .form-card{background:linear-gradient(145deg,#162338,#0f1b29);border:1px solid #223754;border-radius:22px;box-shadow:0 24px 80px #00000045;overflow:hidden}
        .source-section{padding:24px 28px;background:#ffffff05;border-bottom:1px solid #223754}
        .details-section{padding:8px 28px 6px}
        label{display:block;margin:19px 0 9px;font-size:12px;font-weight:600;color:#bbc6d8;letter-spacing:.2px}
        .source-section label{margin-top:0}
        input,select{display:block;width:100%;min-width:0;min-height:50px;padding:13px 14px;border-radius:10px;border:1px solid #2f3a46;background:#07111b;color:#f5f7fb;font:inherit;font-size:16px;transition:border-color .15s,box-shadow .15s}
        select{cursor:pointer;padding-inline-end:32px}
        input:hover,select:hover{border-color:#4c6d95}
        input:focus-visible,select:focus-visible{outline:0;border-color:#69a8ff;box-shadow:0 0 0 3px #5fa4ff2e}
        input:autofill{box-shadow:0 0 0 100px #0f1b29 inset}
        .credentials-row{display:grid;grid-template-columns:1fr 1fr;gap:16px}
        .credentials-row>div{min-width:0}
        .field-group{display:none}.field-group.active{display:block}
        .field-group p{font-size:12px;margin-top:10px}
        .submit-section{padding:24px 28px 28px}
        button{display:flex;align-items:center;justify-content:center;gap:14px;width:100%;min-height:52px;padding:14px 20px;border:1px solid #8bbcff;border-radius:11px;background:linear-gradient(110deg,#8bbcff,#69a8ff);color:#07111b;font:inherit;font-weight:750;font-size:15px;cursor:pointer;box-shadow:0 4px 20px #5fa4ff26;transition:filter .15s,transform .15s}
        button:hover{filter:brightness(1.08)}button:active{transform:translateY(1px)}
        button:focus-visible{outline:2px solid #f4f8ff;outline-offset:4px}
        .button-arrow{font-size:21px;line-height:1}[dir=rtl] .button-arrow{transform:scaleX(-1)}
        .warning{display:flex;align-items:flex-start;gap:11px;border:1px solid #ffc76633;border-radius:12px;background:#ffc7660a;padding:14px 16px;margin-top:20px}
        .warning p{font-size:12px;line-height:1.6;color:#ffd996}
        .warning-icon{display:grid;place-items:center;flex-shrink:0;width:17px;height:17px;border:1px solid #ffc766;border-radius:50%;font-size:11px;font-weight:700;color:#ffc766;margin-top:2px}
        footer{padding:20px 20px 0;color:#7f8da5;font-size:11px;line-height:1.7;text-align:center}
        .result{text-align:center;padding:48px 28px}.result p{max-width:420px;margin:0 auto 14px}.result .result-detail{color:#f5f7fb;white-space:pre-line;overflow-wrap:anywhere}.result .result-detail:last-of-type{margin-bottom:20px}
        .result-icon{display:grid;place-items:center;width:64px;height:64px;margin:0 auto 24px;border-radius:50%;font-size:30px}
        .success{color:#4fd39a;background:#4fd39a14;border:1px solid #4fd39a44}
        .pending{color:#8bbcff;background:#69a8ff14;border:1px solid #69a8ff44}
        .failure{color:#ff5c61;background:#ff5c6114;border:1px solid #ff5c6144}
        @media(max-width:480px){body{padding:28px 20px}.brand{margin-bottom:34px}.source-section{padding:20px}.details-section{padding:4px 20px}.submit-section{padding:22px 20px}.credentials-row{grid-template-columns:1fr;gap:0}.form-card{border-radius:18px}}
        @media(prefers-reduced-motion:reduce){*{transition:none!important}}
    """.trimIndent()

fun companionPageBrand(title: String): String = """
        <div class="brand">
          <span class="brand-mark" aria-hidden="true"><svg viewBox="0 0 32 32" fill="none"><path d="M8 9h16v11H8z" stroke="currentColor" stroke-width="2" stroke-linejoin="round"/><path d="m14 12 6 3.5-6 3.5v-7Z" fill="currentColor"/><path d="M12 24h8" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg></span>
          <span>${title.companionEscapeHtml()}</span>
        </div>
    """.trimIndent()

private fun String.companionEscapeHtml(): String = replace("&", "&amp;")
    .replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")

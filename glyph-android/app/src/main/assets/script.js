const alph={
script:'abcdefghijklmnopqrstuvwxyz'.split('').map((_,i)=>Array.from('𝒶𝒷𝒸𝒹𝑒𝒻𝑔𝒽𝒾𝒿𝓀𝓁𝓂𝓃𝑜𝓅𝓆𝓇𝓈𝓉𝓊𝓋𝓌𝓍𝓎𝓏')[i],
gothic:Array.from('𝔞𝔟𝔠𝔡𝔢𝔣𝔤𝔥𝔦𝔧𝔨𝔩𝔪𝔫𝔬𝔭𝔮𝔯𝔰𝔱𝔲𝔳𝔴𝔵𝔶𝔷'),
wide:Array.from('ａｂｃｄｅｆｇｈｉｊｋｌｍｎｏｐｑｒｓｔｕｖｗｘｙｚ'),
circle:Array.from('ⓐⓑⓒⓓⓔⓕⓖⓗⓘⓙⓚⓛⓜⓝⓞⓟⓠⓡⓢⓣⓤⓥⓦⓧⓨⓩ')};
let style='script',cat='all',built='';
const data=[...'❥❣♡♥ღდ۵ლෆ୨୧'].map(x=>[x,'hearts']).concat([...'✦✧✩✪★☆⋆⁂⭒✴𖤐⟡'].map(x=>[x,'stars']),[...'〄༄࿐꧁꧂༺༻『』⌜⌝𖦹⸙⸻'].map(x=>[x,'ornaments']),[...'☯☾☼♛♕♧♢⚜⛧※〰⌘⁺'].map(x=>[x,'signs']));
const $=id=>document.getElementById(id);
function transform(s){return Array.from(s).map(c=>{let i=c.toLowerCase().charCodeAt(0)-97;return i>=0&&i<26?alph[style][i]:c}).join('')}
function update(){let s=$('source').value;$('count').textContent=Array.from(s).length+' / 500';$('result').textContent=transform(s);$('hint').textContent=/[А-Яа-яЁё]/.test(s)?'Кириллица сохранена · латиница оформлена':'Латинские символы преобразованы'}
function render(){let q=$('search').value.toLowerCase();$('symbols').innerHTML='';data.filter(([s,c])=>(cat==='all'||cat===c)&&(!q||s.includes(q)||c.includes(q))).forEach(([s])=>{let b=document.createElement('button');b.className='symbol';b.textContent=s;b.onclick=()=>{built+=s;$('assembled').textContent=built;try{GlyphNative.vibrate()}catch(e){}};$('symbols').appendChild(b)})}
function copy(s){if(!s)return;try{GlyphNative.copyText(s)}catch(e){navigator.clipboard?.writeText(s)}$('toast').classList.add('show');setTimeout(()=>$('toast').classList.remove('show'),1400)}
$('source').oninput=update;$('styles').onclick=e=>{let b=e.target.closest('[data-style]');if(!b)return;style=b.dataset.style;document.querySelectorAll('.style').forEach(x=>x.classList.toggle('active',x===b));update()};
$('categories').onclick=e=>{let b=e.target.closest('[data-cat]');if(!b)return;cat=b.dataset.cat;document.querySelectorAll('#categories button').forEach(x=>x.classList.toggle('active',x===b));render()};
$('search').oninput=render;$('copy').onclick=()=>$('result').textContent&&copy($('result').textContent);$('copyAll').onclick=()=>copy(built);$('clear').onclick=()=>{built='';$('assembled').textContent='Нажимай на символы, чтобы собрать строку'};$('settings').onclick=()=>{ $('toast').textContent='Настройки добавим следующим этапом';$('toast').classList.add('show');setTimeout(()=>$('toast').classList.remove('show'),1400)};
update();render();
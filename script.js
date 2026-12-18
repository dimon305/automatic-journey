(() => {
  const root = document.documentElement;
  const progressBar = document.querySelector('#progress');
  const restart = document.querySelector('#restart');
  const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)');

  const calm = {
    bg: [244, 241, 234],
    fg: [45, 55, 55],
    muted: [105, 112, 108],
    accent: [124, 154, 146]
  };

  const dark = {
    bg: [7, 9, 13],
    fg: [220, 214, 200],
    muted: [150, 145, 138],
    accent: [150, 90, 90]
  };

  const clamp = value => Math.min(1, Math.max(0, value));
  const mix = (from, to, amount) => from.map((value, index) => Math.round(value + (to[index] - value) * amount));
  const rgb = values => `rgb(${values.join(', ')})`;

  function channelLuminance(value) {
    const channel = value / 255;
    return channel <= 0.03928 ? channel / 12.92 : ((channel + 0.055) / 1.055) ** 2.4;
  }

  function luminance(color) {
    return 0.2126 * channelLuminance(color[0]) + 0.7152 * channelLuminance(color[1]) + 0.0722 * channelLuminance(color[2]);
  }

  function contrast(first, second) {
    const firstLuminance = luminance(first);
    const secondLuminance = luminance(second);
    const lighter = Math.max(firstLuminance, secondLuminance);
    const darker = Math.min(firstLuminance, secondLuminance);
    return (lighter + 0.05) / (darker + 0.05);
  }

  function readableColor(background, calmColor, darkColor) {
    return contrast(background, calmColor) >= contrast(background, darkColor) ? calmColor : darkColor;
  }

  function update() {
    const max = root.scrollHeight - window.innerHeight;
    const value = max > 0 ? clamp(window.scrollY / max) : 0;
    const background = mix(calm.bg, dark.bg, value);
    const foreground = readableColor(background, calm.fg, dark.fg);
    const muted = readableColor(background, calm.muted, dark.muted);
    const accent = mix(calm.accent, dark.accent, value);

    root.style.setProperty('--progress', value);
    root.style.setProperty('--bg', rgb(background));
    root.style.setProperty('--fg', rgb(foreground));
    root.style.setProperty('--muted', rgb(muted));
    root.style.setProperty('--accent', rgb(accent));
    progressBar.style.transform = `scaleX(${value})`;
  }

  window.addEventListener('scroll', update, { passive: true });
  window.addEventListener('resize', update);
  restart.addEventListener('click', () => {
    window.scrollTo({ top: 0, behavior: reduceMotion.matches ? 'auto' : 'smooth' });
  });
  update();
})();

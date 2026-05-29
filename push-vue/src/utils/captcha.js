/**
 * 前端图形验证码工具（纯前端校验，仅防简单脚本）
 * 使用：生成随机码 + 在 canvas 上绘制干扰线与扭曲字符
 */

const CHAR_POOL = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789' // 去掉易混淆的 0/O、1/I

function randomInt(min, max) {
  return Math.floor(Math.random() * (max - min + 1)) + min
}

/**
 * 生成指定长度的随机验证码字符串
 * @param {number} length 默认 4
 * @returns {string}
 */
export function generateCaptchaCode(length = 4) {
  let s = ''
  for (let i = 0; i < length; i++) {
    s += CHAR_POOL[randomInt(0, CHAR_POOL.length - 1)]
  }
  return s
}

/**
 * 在 canvas 上绘制验证码
 * @param {HTMLCanvasElement} canvas
 * @param {string} code
 * @param {object} options
 * @param {number} options.width
 * @param {number} options.height
 */
export function drawCaptcha(canvas, code, options = {}) {
  if (!canvas || typeof canvas.getContext !== 'function') return

  const width = options.width ?? 120
  const height = options.height ?? 40
  const dpr = typeof window !== 'undefined' ? window.devicePixelRatio || 1 : 1

  canvas.style.width = `${width}px`
  canvas.style.height = `${height}px`
  canvas.width = width * dpr
  canvas.height = height * dpr

  const ctx = canvas.getContext('2d')
  if (!ctx) return
  ctx.scale(dpr, dpr)

  ctx.fillStyle = options.background ?? '#f0f4f3'
  ctx.fillRect(0, 0, width, height)

  // 干扰线
  const lineCount = options.lineCount ?? 8
  for (let i = 0; i < lineCount; i++) {
    ctx.strokeStyle = `rgba(${randomInt(40, 180)},${randomInt(40, 180)},${randomInt(40, 180)},0.45)`
    ctx.lineWidth = randomInt(1, 2)
    ctx.beginPath()
    ctx.moveTo(randomInt(0, width), randomInt(0, height))
    ctx.lineTo(randomInt(0, width), randomInt(0, height))
    ctx.stroke()
  }

  // 噪点
  const dotCount = options.dotCount ?? 40
  for (let i = 0; i < dotCount; i++) {
    ctx.fillStyle = `rgba(${randomInt(0, 255)},${randomInt(0, 255)},${randomInt(0, 255)},0.35)`
    ctx.fillRect(randomInt(0, width - 1), randomInt(0, height - 1), randomInt(1, 2), randomInt(1, 2))
  }

  // 字符（位置、角度、颜色随机）
  const chars = String(code).split('')
  const step = width / (chars.length + 1)
  chars.forEach((ch, i) => {
    ctx.save()
    const fontSize = randomInt(18, 24)
    ctx.font = `bold ${fontSize}px Arial, "Segoe UI", sans-serif`
    ctx.fillStyle = `rgb(${randomInt(20, 100)},${randomInt(20, 100)},${randomInt(20, 100)})`
    const x = step * (i + 0.5)
    const y = height / 2 + fontSize / 3
    ctx.translate(x, y)
    ctx.rotate((randomInt(-28, 28) * Math.PI) / 180)
    ctx.fillText(ch, -fontSize / 3, 0)
    ctx.restore()
  })
}

/**
 * 校验用户输入是否与验证码一致（忽略大小写、去空格）
 * @param {string} input
 * @param {string} code
 */
export function matchCaptcha(input, code) {
  if (input == null || code == null) return false
  return String(input).trim().toUpperCase() === String(code).trim().toUpperCase()
}

import test from 'node:test'
import assert from 'node:assert/strict'
import worker from './index.mjs'
const env = {SARVAM_API_KEY:'dummy', DEMO_TOKEN:'demo'}
const ask = (text, token='demo', config=env, call=()=>{throw Error()}) =>
  worker.fetch(new Request('https://example.org/ask',{method:'POST',
    headers:{Authorization:'Bearer '+token},body:JSON.stringify({language:'Telugu',text})}),config,null,call)
test('rejects missing secrets, unauthorized requests and invalid notes', async ()=>{
  assert.equal((await ask('ok','demo',{})).status,503)
  assert.equal((await ask('ok','bad')).status,401)
  for(const x of [' ','a'.repeat(4001),42]) assert.equal((await ask(x)).status,400)
})
test('only returns the assistant text', async ()=>{
  const r=await ask('hello','demo',env,async (url,opts)=>{
    assert.equal(opts.headers['api-subscription-key'],'dummy')
    assert.match(JSON.parse(opts.body).messages[0].content,/Telugu/)
    return Response.json({choices:[{message:{content:'నమస్తే'}}],secret:'dummy'})
  })
  assert.deepEqual(await r.json(),{answer:'నమస్తే'})
})
test('masks upstream errors',async()=>assert.equal((await ask('ok')).status,502))

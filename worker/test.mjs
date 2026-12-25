import test from 'node:test'
import assert from 'node:assert/strict'
import worker from './index.mjs'
const env = {SARVAM_API_KEY:'dummy', DEMO_TOKEN:'demo'}
const ask = (text, token='demo', config=env, call=()=>{throw Error()}) =>
  worker.fetch(new Request('https://example.org/ask',{method:'POST',
    headers:{'Content-Type':'application/json',Authorization:'Bearer '+token},body:JSON.stringify({language:'Telugu',text})}),config,null,call)
test('rejects missing secrets, unauthorized requests and invalid notes', async ()=>{
  assert.equal((await ask('ok','demo',{})).status,503)
  assert.equal((await ask('ok','bad')).status,401)
  for(const x of [' ','a'.repeat(4001),42]) assert.equal((await ask(x)).status,400)
})
test('only returns the assistant text', async ()=>{
  const r=await ask('hello','demo',env,async (url,opts)=>{
    assert.equal(opts.redirect,'manual')
    assert.equal(opts.headers['api-subscription-key'],'dummy')
    assert.match(JSON.parse(opts.body).messages[0].content,/Telugu/)
    return Response.json({choices:[{message:{content:'నమస్తే'}}],secret:'dummy'})
  })
  assert.deepEqual(await r.json(),{answer:'నమస్తే'})
})
test('masks upstream errors',async()=>assert.equal((await ask('ok')).status,502))

test('health checks do not call the provider or reveal secrets', async () => {
  for (const config of [{}, env]) {
    const r = await worker.fetch(new Request('https://example.org/health'), config)
    assert.deepEqual(await r.json(), {service:'INDRIYA', configured: config === env})
    assert.equal(r.headers.get('Cache-Control'), 'no-store')
  }
})
test('rejects oversized requests before parsing', async () => {
  assert.equal((await ask('a'.repeat(33000))).status,413)
})
for (const [path, endpoint, model, response] of [
  ['translate','translate','mayura:v1',{translated_text:'సరే'}],
  ['speak','text-to-speech','bulbul:v3',{audios:['YWJj']}],
  ['transcribe','speech-to-text','saaras:v3',{transcript:'నమస్కారం'}]
]) {
  test(path+' uses correct route, model and response',async()=>{
    const audio=path==='transcribe'
    const req=new Request('https://example.org/'+path+'?language=Telugu',{method:'POST',
      headers:{Authorization:'Bearer demo','Content-Type':audio?'audio/mpeg':'application/json'},
      body:audio?'sample':JSON.stringify({text:'ok',language:'Telugu'})})
    const r=await worker.fetch(req,env,null,async(url,opts)=>{
      assert.equal(url,'https://api.sarvam.ai/'+endpoint)
      assert.equal(audio?opts.body.get('model'):JSON.parse(opts.body).model,model)
      return Response.json(response)
    })
    assert.equal(r.status,200)
    assert.deepEqual(await r.json(),{answer:response.translated_text||response.transcript||response.audios[0]})
  })
}

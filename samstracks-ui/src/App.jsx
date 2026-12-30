import { useEffect, useState } from 'react'

const today = () => new Date().toLocaleDateString('en-CA')
const values = e => { e.preventDefault(); return Object.fromEntries(new FormData(e.target)) }

export default function App() {
  const [auth, setAuth] = useState(null)
  const [tab, setTab] = useState('mark')
  const [msg, setMsg] = useState('')

  async function api(path, body, token = auth) {
    const res = await fetch('/api' + path, {
      method: body ? 'POST' : 'GET',
      headers: { Authorization: token, 'Content-Type': 'application/json' },
      body: body && JSON.stringify(body)
    })
    if (!res.ok) throw new Error(res.status === 401 ? 'Wrong username or password'
      : res.status === 409 ? 'That already exists' : 'Request failed. Is the backend running?')
    const text = await res.text()
    return text ? JSON.parse(text) : null
  }

  async function login(e) {
    const { username, password } = values(e)
    const token = 'Basic ' + btoa(username + ':' + password)
    try { await api('/students', null, token); setAuth(token); setMsg('') }
    catch (err) { setMsg(err.message) }
  }

  if (!auth) return (
    <form onSubmit={login}>
      <h1>SAMSTRACKS</h1>
      <input name="username" placeholder="Username" required />
      <input name="password" type="password" placeholder="Password" required />
      <button>Log in</button>
      <p>{msg}</p>
    </form>
  )

  const props = { api, setMsg }
  return (
    <>
      <h1>SAMSTRACKS</h1>
      {[['mark', 'Mark attendance'], ['records', 'Records'], ['add', 'Add people']].map(([key, label]) =>
        <button key={key} disabled={tab === key} onClick={() => { setTab(key); setMsg('') }}>{label}</button>)}
      <button onClick={() => { setAuth(null); setTab('mark') }}>Log out</button>
      <p>{msg}</p>
      {tab === 'mark' ? <Mark {...props} /> : tab === 'records' ? <Records {...props} /> : <Add {...props} />}
    </>
  )
}

function Mark({ api, setMsg }) {
  const [date, setDate] = useState(today())
  const [rows, setRows] = useState([])

  useEffect(() => {
    let stale = false
    setRows([])
    Promise.all([api('/students'), api('/attendance?date=' + date)])
      .then(([students, marks]) => {
        if (!stale) setRows(students.map(s => ({ ...s, present: marks.find(m => m.studentId === s.id)?.present ?? true })))
      })
      .catch(e => setMsg(e.message))
    return () => { stale = true }
  }, [date])

  const save = () => api('/attendance', rows.map(r => ({ studentId: r.id, date, present: r.present })))
    .then(() => setMsg('Attendance saved for ' + date))
    .catch(e => setMsg(e.message))

  return (
    <>
      <input type="date" value={date} max={today()} onChange={e => e.target.value && setDate(e.target.value)} />
      <table>
        <thead><tr><th>Roll no</th><th>Name</th><th>Present</th></tr></thead>
        <tbody>{rows.map(r => (
          <tr key={r.id}><td>{r.rollNo}</td><td>{r.name}</td>
            <td><input type="checkbox" checked={r.present}
              onChange={() => setRows(rows.map(x => x.id === r.id ? { ...x, present: !x.present } : x))} /></td></tr>
        ))}</tbody>
      </table>
      <button onClick={save} disabled={!rows.length}>Save attendance</button>
    </>
  )
}

function Records({ api, setMsg }) {
  const [list, setList] = useState([])
  const [picked, setPicked] = useState(null)

  useEffect(() => { api('/attendance/summary').then(setList).catch(e => setMsg(e.message)) }, [])

  const open = s => api('/attendance/student/' + s.studentId)
    .then(history => setPicked({ name: s.name, history }))
    .catch(e => setMsg(e.message))

  return (
    <>
      <table>
        <thead><tr><th>Name</th><th>Present / total</th><th>Percentage</th><th></th></tr></thead>
        <tbody>{list.map(s => (
          <tr key={s.studentId}><td>{s.name}</td><td>{s.present} / {s.total}</td>
            <td>{s.total ? Math.round(100 * s.present / s.total) + '%' : 'No records'}</td>
            <td><button onClick={() => open(s)}>History</button></td></tr>
        ))}</tbody>
      </table>
      {picked && <><h2>{picked.name}</h2>
        <ul>{picked.history.map(h => <li key={h.date}>{h.date}: {h.present ? 'Present' : 'Absent'}</li>)}</ul></>}
    </>
  )
}

function Add({ api, setMsg }) {
  const submit = (path, done) => e => {
    const form = e.target
    api(path, values(e)).then(() => { setMsg(done); form.reset() }).catch(err => setMsg(err.message))
  }
  return (
    <>
      <h2>New student</h2>
      <form onSubmit={submit('/students', 'Student added')}>
        <input name="rollNo" placeholder="Roll no" required />
        <input name="name" placeholder="Name" required />
        <button>Add student</button>
      </form>
      <h2>New teacher</h2>
      <form onSubmit={submit('/teachers', 'Teacher added')}>
        <input name="username" placeholder="Username" required />
        <input name="password" type="password" placeholder="Password" required />
        <button>Add teacher</button>
      </form>
    </>
  )
}

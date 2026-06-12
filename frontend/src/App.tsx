import React, { useEffect, useState } from 'react'
import axios from 'axios'

type Attendant = {
  id: string
  name: string
  team: string
  capacity: number
  currentLoad: number
  status: string
}

type QueueItem = {
  id: string
  user: string
  info: string
  createdAt: string
}

export default function App(){
  const [attendants, setAttendants] = useState<Attendant[]>([])
  const [queues, setQueues] = useState<Record<string, QueueItem[]>>({})
  const [metrics, setMetrics] = useState<any>(null)

  const fetchAll = async () => {
    try{
      const [a, qC, qE, qO, m] = await Promise.all([
        axios.get('/api/attendants'),
        axios.get('/api/teams/Cartao/queue'),
        axios.get('/api/teams/Emprestimo/queue'),
        axios.get('/api/teams/Outros/queue'),
        axios.get('/api/metrics')
      ])
      setAttendants(a.data)
      setQueues({ Cartao: qC.data, Emprestimo: qE.data, Outros: qO.data })
      setMetrics(m.data)
    }catch(e){
      console.error(e)
    }
  }

  useEffect(()=>{
    fetchAll()
    const id = setInterval(fetchAll, 3000)
    return ()=> clearInterval(id)
  },[])

  return (
    <div className="container">
      <h1>FlowPay Dashboard</h1>

      <section>
        <h2>Attendants</h2>
        <div className="grid">
          {attendants.map(a=> (
            <div key={a.id} className="card">
              <strong>{a.name}</strong>
              <div>Team: {a.team}</div>
              <div>Load: {a.currentLoad}/{a.capacity}</div>
              <div>Status: {a.status}</div>
            </div>
          ))}
        </div>
      </section>

      <section>
        <h2>Queues</h2>
        <div className="grid">
          {Object.entries(queues).map(([team, items])=> (
            <div key={team} className="card">
              <strong>{team} ({items.length})</strong>
              <ul>
                {items.map(i=> <li key={i.id}>{i.user}: {i.info}</li>)}
              </ul>
            </div>
          ))}
        </div>
      </section>

      <section>
        <h2>Metrics</h2>
        {metrics && (
          <div className="card">
            <div>Avg wait (s): {Math.round(metrics.avgWaitSeconds)}</div>
            <div>Queue sizes: {JSON.stringify(metrics.queueSizes)}</div>
            <div>Attendants load: {JSON.stringify(metrics.attendantsLoad)}</div>
          </div>
        )}
      </section>
    </div>
  )
}

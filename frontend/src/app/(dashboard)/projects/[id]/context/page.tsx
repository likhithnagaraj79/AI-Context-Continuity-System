'use client'

import { useState } from 'react'
import { useParams } from 'next/navigation'
import { useContext } from '@/hooks/use-api'
import { Sidebar } from '@/components/nav/sidebar'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Badge } from '@/components/ui/badge'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Skeleton } from '@/components/ui/skeleton'
import { Separator } from '@/components/ui/separator'
import { formatDate } from '@/lib/utils'
import { Copy, Check, RefreshCw, Cpu } from 'lucide-react'
import { useToast } from '@/components/ui/use-toast'

const importanceDot = (n: number) =>
  n >= 8 ? 'bg-red-500' : n >= 5 ? 'bg-amber-500' : 'bg-emerald-500'

export default function ContextPage() {
  const { id } = useParams<{ id: string }>()
  const [query, setQuery] = useState('')
  const [activeQuery, setActiveQuery] = useState('')
  const [maxTokens, setMaxTokens] = useState(16000)
  const [copied, setCopied] = useState(false)
  const { toast } = useToast()

  const { data: context, isLoading, refetch, isFetching } = useContext(id, activeQuery || undefined, maxTokens)

  const handleGenerate = () => setActiveQuery(query)

  const handleCopy = async () => {
    if (!context?.contextText) return
    await navigator.clipboard.writeText(context.contextText)
    setCopied(true)
    toast({ title: 'Context copied to clipboard', description: 'Paste it into your AI platform to resume.' })
    setTimeout(() => setCopied(false), 2000)
  }

  return (
    <div className="flex min-h-screen">
      <Sidebar projectId={id} />
      <main className="flex-1 p-8">
        <div className="max-w-5xl mx-auto">
          <div className="mb-6">
            <div className="flex items-center gap-2 mb-1">
              <Cpu className="h-6 w-6 text-primary" />
              <h1 className="text-3xl font-bold tracking-tight">Context Reconstruction</h1>
            </div>
            <p className="text-muted-foreground">Generate an optimized context package to resume your AI workflow</p>
          </div>

          {/* Controls */}
          <Card className="mb-6">
            <CardContent className="pt-5">
              <div className="flex gap-3 items-end">
                <div className="flex-1">
                  <p className="text-sm font-medium mb-2">Focus query (optional)</p>
                  <Input placeholder="What aspect are you picking back up? e.g. 'authentication bug'"
                    value={query} onChange={e => setQuery(e.target.value)}
                    onKeyDown={e => e.key === 'Enter' && handleGenerate()} />
                </div>
                <div className="w-32">
                  <p className="text-sm font-medium mb-2">Max tokens</p>
                  <Input type="number" value={maxTokens} onChange={e => setMaxTokens(Number(e.target.value))} min={1000} max={128000} step={1000} />
                </div>
                <Button onClick={handleGenerate} disabled={isFetching}>
                  <RefreshCw className={`h-4 w-4 mr-2 ${isFetching ? 'animate-spin' : ''}`} />
                  {isFetching ? 'Generating…' : 'Generate'}
                </Button>
              </div>
            </CardContent>
          </Card>

          {isLoading ? (
            <div className="space-y-4">
              <Skeleton className="h-8 w-48" />
              <Skeleton className="h-64 rounded-xl" />
            </div>
          ) : context ? (
            <div className="grid gap-6 lg:grid-cols-3">
              {/* Main context text */}
              <div className="lg:col-span-2 space-y-4">
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-3">
                    <h2 className="font-semibold">Generated Context</h2>
                    <Badge variant="outline">~{context.estimatedTokens.toLocaleString()} tokens</Badge>
                  </div>
                  <Button onClick={handleCopy} variant="outline" size="sm">
                    {copied ? <Check className="h-4 w-4 mr-2 text-emerald-500" /> : <Copy className="h-4 w-4 mr-2" />}
                    {copied ? 'Copied!' : 'Copy'}
                  </Button>
                </div>
                <Card>
                  <CardContent className="pt-4">
                    <pre className="text-xs leading-relaxed whitespace-pre-wrap font-mono text-foreground/90 max-h-[60vh] overflow-y-auto scrollbar-thin">
                      {context.contextText}
                    </pre>
                  </CardContent>
                </Card>
                <p className="text-xs text-muted-foreground">Generated {formatDate(context.generatedAt)}</p>
              </div>

              {/* Memory summary sidebar */}
              <div>
                <h2 className="font-semibold mb-3">Included Memories ({context.memories.length})</h2>
                <div className="space-y-2 max-h-[60vh] overflow-y-auto">
                  {context.memories.length === 0 ? (
                    <p className="text-sm text-muted-foreground">No memories extracted yet.</p>
                  ) : context.memories.map((m, i) => (
                    <Card key={i} className="p-3">
                      <div className="flex items-start gap-2">
                        <div className={`h-2 w-2 rounded-full mt-1 shrink-0 ${importanceDot(m.importance)}`} />
                        <div className="min-w-0">
                          <p className="text-xs font-medium leading-snug">{m.title}</p>
                          <Badge variant="secondary" className="text-[10px] mt-1 h-4">
                            {m.type.replace(/_/g, ' ')}
                          </Badge>
                        </div>
                      </div>
                    </Card>
                  ))}
                </div>
              </div>
            </div>
          ) : (
            <div className="text-center py-16">
              <Cpu className="h-12 w-12 text-muted-foreground mx-auto mb-4" />
              <p className="text-muted-foreground">Click Generate to build your context package.</p>
            </div>
          )}
        </div>
      </main>
    </div>
  )
}

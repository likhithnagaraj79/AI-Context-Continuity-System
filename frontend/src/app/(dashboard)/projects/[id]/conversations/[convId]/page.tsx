'use client'

import { useParams } from 'next/navigation'
import Link from 'next/link'
import { useConversationEvents } from '@/hooks/use-api'
import { Sidebar } from '@/components/nav/sidebar'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Skeleton } from '@/components/ui/skeleton'
import { formatDate } from '@/lib/utils'
import { ArrowLeft, User, Bot, Paperclip } from 'lucide-react'
import { cn } from '@/lib/utils'

export default function ConversationPage() {
  const { id, convId } = useParams<{ id: string; convId: string }>()
  const { data: events, isLoading } = useConversationEvents(id, convId)

  return (
    <div className="flex min-h-screen">
      <Sidebar projectId={id} />
      <main className="flex-1 flex flex-col">
        <div className="border-b px-8 py-4 flex items-center gap-4">
          <Link href={`/dashboard/projects/${id}`}>
            <Button variant="ghost" size="icon" className="h-8 w-8">
              <ArrowLeft className="h-4 w-4" />
            </Button>
          </Link>
          <div>
            <h1 className="font-semibold">Conversation</h1>
            <p className="text-xs text-muted-foreground">{events?.length ?? 0} events</p>
          </div>
        </div>

        <div className="flex-1 overflow-y-auto p-6 space-y-4 max-w-3xl mx-auto w-full">
          {isLoading ? (
            [1,2,3,4].map(i => <Skeleton key={i} className="h-24 rounded-xl" />)
          ) : events?.map(event => (
            <div key={event.id} className={cn('flex gap-3', event.eventType === 'USER_MESSAGE' && 'flex-row-reverse')}>
              <div className={cn('flex-shrink-0 w-7 h-7 rounded-full flex items-center justify-center',
                event.eventType === 'USER_MESSAGE' ? 'bg-primary text-primary-foreground' : 'bg-muted')}>
                {event.eventType === 'USER_MESSAGE' ? <User className="h-4 w-4" /> :
                 event.eventType === 'AI_RESPONSE' ? <Bot className="h-4 w-4" /> :
                 <Paperclip className="h-4 w-4" />}
              </div>
              <div className={cn('max-w-[80%] rounded-2xl px-4 py-3',
                event.eventType === 'USER_MESSAGE'
                  ? 'bg-primary text-primary-foreground rounded-tr-sm'
                  : 'bg-muted rounded-tl-sm')}>
                <p className="text-sm whitespace-pre-wrap break-words leading-relaxed">{event.content}</p>
                <p className={cn('text-xs mt-1.5', event.eventType === 'USER_MESSAGE' ? 'text-primary-foreground/70' : 'text-muted-foreground')}>
                  {formatDate(event.capturedAt)}
                </p>
              </div>
            </div>
          ))}
          {events?.length === 0 && (
            <p className="text-center text-muted-foreground py-12">No events in this conversation.</p>
          )}
        </div>
      </main>
    </div>
  )
}

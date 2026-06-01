'use client'

import Link from 'next/link'
import { usePathname } from 'next/navigation'
import { LayoutDashboard, FolderOpen, Brain, GitBranch, FileText, LogOut, Cpu } from 'lucide-react'
import { cn } from '@/lib/utils'
import { useAuth } from '@/hooks/use-auth'
import { Button } from '@/components/ui/button'

const navItems = [
  { href: '/dashboard', label: 'Projects', icon: FolderOpen },
]

const projectNavItems = (id: string) => [
  { href: `/dashboard/projects/${id}`, label: 'Conversations', icon: GitBranch },
  { href: `/dashboard/projects/${id}/memories`, label: 'Memories', icon: Brain },
  { href: `/dashboard/projects/${id}/context`, label: 'Context', icon: Cpu },
  { href: `/dashboard/projects/${id}/files`, label: 'Files', icon: FileText },
]

export function Sidebar({ projectId }: { projectId?: string }) {
  const pathname = usePathname()
  const { user, signOut } = useAuth()

  return (
    <aside className="flex flex-col w-60 min-h-screen border-r bg-card px-3 py-4">
      <div className="flex items-center gap-2 px-3 mb-6">
        <LayoutDashboard className="h-5 w-5 text-primary" />
        <span className="font-semibold text-sm">AI Context</span>
      </div>

      <nav className="flex-1 space-y-1">
        {navItems.map(item => (
          <Link key={item.href} href={item.href}
            className={cn('flex items-center gap-3 rounded-md px-3 py-2 text-sm transition-colors',
              pathname === item.href
                ? 'bg-primary text-primary-foreground'
                : 'text-muted-foreground hover:bg-accent hover:text-accent-foreground')}>
            <item.icon className="h-4 w-4" />
            {item.label}
          </Link>
        ))}

        {projectId && (
          <>
            <div className="pt-4 pb-1 px-3">
              <p className="text-xs font-medium text-muted-foreground uppercase tracking-wider">Project</p>
            </div>
            {projectNavItems(projectId).map(item => (
              <Link key={item.href} href={item.href}
                className={cn('flex items-center gap-3 rounded-md px-3 py-2 text-sm transition-colors',
                  pathname === item.href
                    ? 'bg-primary text-primary-foreground'
                    : 'text-muted-foreground hover:bg-accent hover:text-accent-foreground')}>
                <item.icon className="h-4 w-4" />
                {item.label}
              </Link>
            ))}
          </>
        )}
      </nav>

      <div className="border-t pt-4 mt-4">
        <div className="px-3 mb-2">
          <p className="text-xs font-medium truncate">{user?.displayName ?? user?.email}</p>
          <p className="text-xs text-muted-foreground truncate">{user?.email}</p>
        </div>
        <Button variant="ghost" size="sm" className="w-full justify-start text-muted-foreground" onClick={signOut}>
          <LogOut className="h-4 w-4 mr-2" />
          Sign out
        </Button>
      </div>
    </aside>
  )
}

package com.example.data

object SupabaseSchemaBlueprint {

    val envTemplate: String = """
        # Public Client Config (Safe for frontend / mobile client)
        SUPABASE_URL=https://YOUR_PROJECT_REF.supabase.co
        SUPABASE_ANON_KEY=YOUR_SUPABASE_ANON_KEY
        SAFEPAY_PUBLIC_KEY=YOUR_SAFEPAY_PUBLIC_KEY
        
        # Server-Side / Edge Functions ONLY (NEVER ship in Android APK or browser bundle)
        # SUPABASE_SERVICE_ROLE_KEY=...
        # SAFEPAY_SECRET_KEY=...
        # SAFEPAY_WEBHOOK_SECRET=...
    """.trimIndent()

    val sqlSchema: String = """
        -- AI GALAXY — Supabase PostgreSQL Schema (10 Core Tables + RLS)
        -- Initial budget: $0 (Supabase Free Tier)
        
        CREATE EXTENSION IF NOT EXISTS "pgcrypto";
        
        -- 1. users (managed by Supabase Auth: auth.users)
        -- Application tables reference auth.users(id).
        
        -- 2. profiles
        CREATE TABLE IF NOT EXISTS public.profiles (
          id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
          email TEXT NOT NULL,
          full_name TEXT,
          avatar_url TEXT,
          role TEXT NOT NULL DEFAULT 'member' CHECK (role IN ('member', 'admin')),
          membership_tier TEXT NOT NULL DEFAULT 'free' CHECK (membership_tier IN ('free', 'galaxy_pro')),
          created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
          updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
        );
        
        -- 3. categories
        CREATE TABLE IF NOT EXISTS public.categories (
          id TEXT PRIMARY KEY,
          name TEXT NOT NULL UNIQUE,
          slug TEXT NOT NULL UNIQUE,
          description TEXT NOT NULL,
          sort_order INT NOT NULL DEFAULT 0,
          created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
        );
        
        -- 4. ai_tools
        CREATE TABLE IF NOT EXISTS public.ai_tools (
          id TEXT PRIMARY KEY,
          name TEXT NOT NULL,
          developer TEXT NOT NULL,
          tagline TEXT NOT NULL,
          description TEXT NOT NULL,
          category_id TEXT NOT NULL REFERENCES public.categories(id),
          pricing_model TEXT NOT NULL CHECK (pricing_model IN ('free', 'freemium', 'paid')),
          verified_pricing_summary TEXT NOT NULL,
          has_free_tier BOOLEAN NOT NULL DEFAULT FALSE,
          official_url TEXT NOT NULL,
          affiliate_url TEXT,
          is_featured BOOLEAN NOT NULL DEFAULT FALSE,
          is_trending BOOLEAN NOT NULL DEFAULT FALSE,
          is_recently_added BOOLEAN NOT NULL DEFAULT FALSE,
          is_sponsored BOOLEAN NOT NULL DEFAULT FALSE,
          features JSONB NOT NULL DEFAULT '[]'::jsonb,
          use_cases JSONB NOT NULL DEFAULT '[]'::jsonb,
          platforms JSONB NOT NULL DEFAULT '[]'::jsonb,
          created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
          updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
        );
        
        -- 5. favorites
        CREATE TABLE IF NOT EXISTS public.favorites (
          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
          user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
          tool_id TEXT NOT NULL REFERENCES public.ai_tools(id) ON DELETE CASCADE,
          created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
          UNIQUE (user_id, tool_id)
        );
        
        -- 6. collections
        CREATE TABLE IF NOT EXISTS public.collections (
          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
          user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
          name TEXT NOT NULL,
          description TEXT DEFAULT '',
          tool_ids JSONB NOT NULL DEFAULT '[]'::jsonb,
          created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
          updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
        );
        
        -- 7. subscriptions
        CREATE TABLE IF NOT EXISTS public.subscriptions (
          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
          user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
          plan_code TEXT NOT NULL CHECK (plan_code IN ('free', 'galaxy_pro_monthly', 'galaxy_pro_annual')),
          status TEXT NOT NULL CHECK (status IN ('inactive', 'active', 'past_due', 'canceled')),
          provider TEXT NOT NULL DEFAULT 'safepay',
          provider_subscription_id TEXT,
          current_period_start TIMESTAMPTZ,
          current_period_end TIMESTAMPTZ,
          cancel_at_period_end BOOLEAN NOT NULL DEFAULT FALSE,
          created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
        );
        
        -- 8. payments
        CREATE TABLE IF NOT EXISTS public.payments (
          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
          user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
          subscription_id UUID REFERENCES public.subscriptions(id) ON DELETE SET NULL,
          provider TEXT NOT NULL DEFAULT 'safepay',
          provider_reference TEXT UNIQUE,
          amount_pkr INTEGER NOT NULL,
          currency TEXT NOT NULL DEFAULT 'PKR',
          status TEXT NOT NULL CHECK (status IN ('pending', 'verified', 'failed', 'refunded')),
          verified_via_webhook BOOLEAN NOT NULL DEFAULT FALSE,
          created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
        );
        
        -- 9. newsletter_subscribers
        CREATE TABLE IF NOT EXISTS public.newsletter_subscribers (
          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
          email TEXT NOT NULL UNIQUE,
          confirmed BOOLEAN NOT NULL DEFAULT FALSE,
          created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
        );
        
        -- 10. blog_posts
        CREATE TABLE IF NOT EXISTS public.blog_posts (
          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
          slug TEXT NOT NULL UNIQUE,
          title TEXT NOT NULL,
          meta_description TEXT NOT NULL,
          content_markdown TEXT NOT NULL,
          published BOOLEAN NOT NULL DEFAULT FALSE,
          published_at TIMESTAMPTZ,
          created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
        );
        
        -- Row Level Security (Zero-Trust Baseline)
        ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
        ALTER TABLE public.favorites ENABLE ROW LEVEL SECURITY;
        ALTER TABLE public.collections ENABLE ROW LEVEL SECURITY;
        ALTER TABLE public.subscriptions ENABLE ROW LEVEL SECURITY;
        ALTER TABLE public.payments ENABLE ROW LEVEL SECURITY;
        
        CREATE POLICY "Public read categories" ON public.categories FOR SELECT USING (true);
        CREATE POLICY "Public read tools" ON public.ai_tools FOR SELECT USING (true);
        CREATE POLICY "Users read own profile" ON public.profiles FOR SELECT USING (auth.uid() = id);
        CREATE POLICY "Users manage own favorites" ON public.favorites FOR ALL USING (auth.uid() = user_id);
        CREATE POLICY "Users manage own collections" ON public.collections FOR ALL USING (auth.uid() = user_id);
        CREATE POLICY "Users read own subscriptions" ON public.subscriptions FOR SELECT USING (auth.uid() = user_id);
        CREATE POLICY "Users read own payments" ON public.payments FOR SELECT USING (auth.uid() = user_id);
    """.trimIndent()
}

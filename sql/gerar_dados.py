#!/usr/bin/env python3
"""Gera sql/dados.sql (carga inicial). Semente fixa -> resultado reproduzível.
Uso: python3 sql/gerar_dados.py > sql/dados.sql
Durações e datas de lançamento do catálogo são aproximadas/ilustrativas;
o SpotifyImporter traz os dados reais pela API."""
import random, datetime as dt, math
random.seed(2026)
q = lambda s: "NULL" if s is None else "'" + str(s).replace("\\", "\\\\").replace("'", "''") + "'"
b = lambda v: "TRUE" if v else "FALSE"

# ---------- catálogo ----------
GENEROS = ["Rock","Hard Rock","Pop","R&B","Soul","Eletrônica","Pop Rock","Rock Alternativo",
           "Grunge","Rock Progressivo","Rock Brasileiro","Hip Hop"]
ARTISTAS = {  # nome: (país, seguidores, gêneros)
 "Queen":("Reino Unido",50000000,["Rock","Hard Rock"]),
 "Michael Jackson":("Estados Unidos",45000000,["Pop","R&B"]),
 "Legião Urbana":("Brasil",9000000,["Rock Brasileiro","Pop Rock"]),
 "Daft Punk":("França",13000000,["Eletrônica"]),
 "Adele":("Reino Unido",60000000,["Pop","Soul"]),
 "Coldplay":("Reino Unido",55000000,["Pop Rock","Rock Alternativo"]),
 "Nirvana":("Estados Unidos",30000000,["Grunge","Rock Alternativo"]),
 "Pink Floyd":("Reino Unido",20000000,["Rock Progressivo","Rock"]),
 "Beyoncé":("Estados Unidos",35000000,["R&B","Pop"]),
 "Dua Lipa":("Reino Unido",40000000,["Pop","Eletrônica"]),
 "The Weeknd":("Canadá",45000000,["R&B","Pop"]),
 "Pharrell Williams":("Estados Unidos",8000000,["R&B","Hip Hop"]),
 "Kendrick Lamar":("Estados Unidos",30000000,["Hip Hop"]),
 "Julian Casablancas":("Estados Unidos",1500000,["Rock Alternativo"]),
}
# (artista, álbum, data, [(faixa, [participações])])
ALBUNS = [
 ("Queen","A Night at the Opera","1975-11-21",[("Death on Two Legs",[]),("'39",[]),("You're My Best Friend",[]),("Love of My Life",[]),("Bohemian Rhapsody",[])]),
 ("Queen","News of the World","1977-10-28",[("We Will Rock You",[]),("We Are the Champions",[]),("Sheer Heart Attack",[]),("Spread Your Wings",[]),("My Melancholy Blues",[])]),
 ("Michael Jackson","Thriller","1982-11-30",[("Wanna Be Startin' Somethin'",[]),("Human Nature",[]),("Billie Jean",[]),("Beat It",[]),("Thriller",[])]),
 ("Legião Urbana","Dois","1986-01-01",[("Eduardo e Mônica",[]),("Tempo Perdido",[]),("Índios",[]),("Quase Sem Querer",[]),("Andrea Doria",[])]),
 ("Legião Urbana","Que País É Esse 1978/1987","1987-01-01",[("Que País É Esse",[]),("Faroeste Caboclo",[]),("Angra dos Reis",[]),("Eu Sei",[]),("Química",[])]),
 ("Daft Punk","Discovery","2001-03-12",[("One More Time",[]),("Aerodynamic",[]),("Digital Love",[]),("Harder, Better, Faster, Stronger",[]),("Something About Us",[])]),
 ("Daft Punk","Random Access Memories","2013-05-17",[("Give Life Back to Music",[]),("Instant Crush",["Julian Casablancas"]),("Lose Yourself to Dance",["Pharrell Williams"]),("Get Lucky",["Pharrell Williams"]),("Doin' It Right",[])]),
 ("Adele","21","2011-01-24",[("Rolling in the Deep",[]),("Rumour Has It",[]),("Turning Tables",[]),("Set Fire to the Rain",[]),("Someone Like You",[])]),
 ("Coldplay","Parachutes","2000-07-10",[("Don't Panic",[]),("Shiver",[]),("Yellow",[]),("Trouble",[]),("Sparks",[])]),
 ("Coldplay","A Rush of Blood to the Head","2002-08-26",[("In My Place",[]),("Politik",[]),("God Put a Smile upon Your Face",[]),("The Scientist",[]),("Clocks",[])]),
 ("Nirvana","Nevermind","1991-09-24",[("Smells Like Teen Spirit",[]),("In Bloom",[]),("Come as You Are",[]),("Lithium",[]),("Polly",[])]),
 ("Pink Floyd","The Dark Side of the Moon","1973-03-01",[("Speak to Me",[]),("Breathe",[]),("Time",[]),("Money",[]),("Us and Them",[])]),
 ("Pink Floyd","Wish You Were Here","1975-09-12",[("Shine On You Crazy Diamond",[]),("Welcome to the Machine",[]),("Have a Cigar",[]),("Wish You Were Here",[])]),
 ("Beyoncé","Lemonade","2016-04-23",[("Sorry",[]),("Hold Up",[]),("Formation",[]),("Daddy Lessons",[]),("Freedom",["Kendrick Lamar"])]),
 ("Dua Lipa","Future Nostalgia","2020-03-27",[("Future Nostalgia",[]),("Don't Start Now",[]),("Cool",[]),("Physical",[]),("Levitating",[])]),
 ("The Weeknd","After Hours","2020-03-20",[("Alone Again",[]),("Heartless",[]),("Blinding Lights",[]),("Hardest to Love",[]),("Scared to Live",[])]),
]
EXPLICITAS = {"Heartless","Formation","Sorry","Freedom","Daddy Lessons","Hold Up"}

out = ["USE streaming_musical;","SET NAMES utf8mb4;",""]
def ins(tabela, cols, rows, chunk=200):
    for i in range(0, len(rows), chunk):
        vals = ",\n  ".join("(" + ",".join(r) + ")" for r in rows[i:i+chunk])
        out.append(f"INSERT INTO {tabela} ({','.join(cols)}) VALUES\n  {vals};")
    out.append("")

gid = {g:i+1 for i,g in enumerate(GENEROS)}
ins("genero",["id","nome"],[[str(gid[g]),q(g)] for g in GENEROS])
aid = {n:i+1 for i,n in enumerate(ARTISTAS)}
ins("artista",["id","nome","pais","seguidores"],[[str(aid[n]),q(n),q(p),str(s)] for n,(p,s,_) in ARTISTAS.items()])
ins("artista_genero",["artista_id","genero_id"],[[str(aid[n]),str(gid[g])] for n,(_,_,gs) in ARTISTAS.items() for g in gs])

albuns, musicas, m_art, m_gen = [], [], [], []
musica_info = {}  # id -> (duracao_ms, peso)
mid = 0
for ai,(art,tit,data,faixas) in enumerate(ALBUNS, start=1):
    albuns.append([str(ai),str(aid[art]),q(tit),q(data)])
    for nf,(ft,feats) in enumerate(faixas, start=1):
        mid += 1
        dur = random.randint(170,330)*1000
        pop = random.randint(45,95)
        musicas.append([str(mid),str(ai),q(ft),str(dur),str(nf),str(pop),b(ft in EXPLICITAS)])
        m_art.append([str(mid),str(aid[art]),q("PRINCIPAL")])
        for f in feats: m_art.append([str(mid),str(aid[f]),q("PARTICIPACAO")])
        for g in ARTISTAS[art][2]: m_gen.append([str(mid),str(gid[g])])
        musica_info[mid] = (dur, pop**2 * random.uniform(0.5,1.5))
ins("album",["id","artista_id","titulo","data_lancamento"],albuns)
ins("musica",["id","album_id","titulo","duracao_ms","numero_faixa","popularidade","explicita"],musicas)
ins("musica_artista",["musica_id","artista_id","papel"],m_art)
ins("musica_genero",["musica_id","genero_id"],m_gen)
NM = mid; NA = len(ARTISTAS)

# ---------- planos ----------
PLANOS = [("Individual",21.90,"ALTA",1),("Duo",27.90,"ALTA",2),("Família",34.90,"MUITO_ALTA",6),("Estudante",11.90,"ALTA",1)]
ins("plano",["id","nome","preco_mensal","qualidade_audio","max_dispositivos"],
    [[str(i),q(n),f"{p:.2f}",q(qa),str(md)] for i,(n,p,qa,md) in enumerate(PLANOS,1)])

# ---------- usuários ----------
NOMES = "Ana Bruno Carla Diego Elisa Felipe Gabriela Henrique Isabela João Karina Lucas Mariana Nicolas Olivia Pedro Rafaela Samuel Tatiane Vinícius Amanda Bernardo Camila Daniel Eduarda Fábio Giovana Heitor".split()
SOBR = "Silva Souza Oliveira Santos Pereira Costa Rodrigues Almeida Nascimento Lima Araújo Ribeiro Carvalho Gomes Martins Rocha Dias Teixeira Moreira Cardoso".split()
import unicodedata
slug = lambda s: unicodedata.normalize("NFD",s).encode("ascii","ignore").decode().lower()
NU = 40
usados=set(); usuarios=[]; tipo={}; cadastro={}
for i in range(1,NU+1):
    while True:
        n=f"{random.choice(NOMES)} {random.choice(SOBR)}"
        if n not in usados: usados.add(n); break
    c = dt.date(2025,6,1)+dt.timedelta(days=random.randint(0,470))
    prem = random.random() < 0.7
    tipo[i]="PREMIUM" if prem else "FREE"; cadastro[i]=c
    usuarios.append([str(i),q(n),q(f"{slug(n).replace(' ','.')}{i}@email.com"),q(c.isoformat()),q(tipo[i]),
                     "NULL" if prem else "6", b(random.random()<0.8) if prem else "NULL"])
ins("usuario",["id","nome","email","data_cadastro","tipo","limite_pulos_hora","offline_habilitado"],usuarios)

# ---------- assinaturas (só premium; 20% trocaram de plano: 1ª cancelada + nova ativa) ----------
ass=[]; k=0
for u in range(1,NU+1):
    if tipo[u]!="PREMIUM": continue
    ini = cadastro[u]
    if random.random()<0.2 and (dt.date(2026,11,1)-ini).days>120:
        fim = ini+dt.timedelta(days=random.randint(60,(dt.date(2026,11,1)-ini).days-30))
        k+=1; ass.append([str(k),str(u),str(random.choice([1,4])),q(ini),q(fim),q("CANCELADA")])
        ini = fim+dt.timedelta(days=1)
        k+=1; ass.append([str(k),str(u),str(random.choice([2,3])),q(ini),"NULL",q("ATIVA")])
    else:
        k+=1; ass.append([str(k),str(u),str(random.choice([1,1,1,2,3,4])),q(ini),"NULL",q("ATIVA")])
ins("assinatura",["id","usuario_id","plano_id","data_inicio","data_fim","status"],ass)

# ---------- reproduções ----------
FIM = dt.datetime(2026,11,26,23,59); INI = dt.datetime(2026,5,1)
HORAS=[1,1,1,1,1,2,3,4,4,3,3,4,5,4,4,4,5,6,8,9,10,10,8,4]
DISP=["Celular","Celular","Celular","Computador","Computador","Smart TV","Caixa de som","Carro"]
pesoU={u:random.uniform(0.3,3) for u in range(1,NU+1)}
ids=list(range(1,NM+1)); pM=[musica_info[m][1] for m in ids]; us=list(pesoU); pU=[pesoU[u] for u in us]
rep=[]
while len(rep)<4500:
    u=random.choices(us,pU)[0]; m=random.choices(ids,pM)[0]
    ini=max(INI,dt.datetime.combine(cadastro[u],dt.time()))
    if ini>=FIM: continue
    d=ini+dt.timedelta(seconds=random.randint(0,int((FIM-ini).total_seconds())))
    d=d.replace(hour=random.choices(range(24),HORAS)[0],minute=random.randint(0,59),second=random.randint(0,59))
    dur=musica_info[m][0]//1000
    seg = dur if random.random()<0.7 else random.randint(5,dur)
    rep.append((d,u,m,seg,random.choice(DISP)))
rep.sort()
ins("reproducao",["usuario_id","musica_id","data_hora","segundos_ouvidos","dispositivo"],
    [[str(u),str(m),q(d.strftime("%Y-%m-%d %H:%M:%S")),str(s),q(dv)] for d,u,m,s,dv in rep])

# ---------- curtidas ----------
cur=set()
while len(cur)<350: cur.add((random.choices(us,pU)[0],random.choices(ids,pM)[0]))
ins("curtida",["usuario_id","musica_id","data_curtida"],
    [[str(u),str(m),q((max(INI,dt.datetime.combine(cadastro[u],dt.time()))+dt.timedelta(days=random.randint(0,60),hours=random.randint(0,23))).strftime("%Y-%m-%d %H:%M:%S"))] for u,m in sorted(cur)])

# ---------- seguidores de artistas ----------
seg=set()
while len(seg)<130: seg.add((random.choice(us),random.randint(1,NA-3)))
ins("usuario_segue_artista",["usuario_id","artista_id","data_seguida"],
    [[str(u),str(a),q((cadastro[u]+dt.timedelta(days=random.randint(0,40))).isoformat())] for u,a in sorted(seg)])

# ---------- playlists ----------
PL=["Treino pesado","Estudar com foco","Rock clássico","Road trip","Domingo tranquilo","Festa em casa","Anos 80","Pop do momento",
    "Para dormir","Churrasco","Trabalhando","Nostalgia","Madrugada","Sexta à noite","Banho cantado","Rock nacional","Eletrônica","Só as melhores",
    "Viagem de carro","Café da manhã","Foco total","Relax","Hits","Favoritas do ano","Mix variado","Pós-balada","Corrida","Cantar junto"]
pls=[]; pms=[]
for i,nome in enumerate(PL,1):
    u=random.choice(us); c=max(cadastro[u],dt.date(2026,1,1))+dt.timedelta(days=random.randint(0,60))
    pls.append([str(i),str(u),q(nome),q(f"Playlist '{nome}'"),b(random.random()<0.6),q(c)])
    for pos,m in enumerate(random.sample(ids,random.randint(8,18)),1):
        pms.append([str(i),str(m),str(pos),q((dt.datetime.combine(c,dt.time(12))+dt.timedelta(minutes=pos*3)).strftime("%Y-%m-%d %H:%M:%S"))])
ins("playlist",["id","usuario_id","nome","descricao","publica","data_criacao"],pls)
ins("playlist_musica",["playlist_id","musica_id","posicao","data_adicao"],pms)
print("\n".join(out))

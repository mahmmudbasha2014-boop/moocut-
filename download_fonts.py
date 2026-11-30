import urllib.request,json,pathlib
root=pathlib.Path(__file__).parent/'app/src/main/assets'
families=['cairo','amiri','tajawal','changa','elmissiri','lateef','scheherazade','arefruqaa','reemkufi','lalezar','lemonada','mada','notoarabic','noto sans','inter','lato','oswald','raleway','merriweather','playfairdisplay','ubuntu','bebasneue']
families=['cairo','amiri','tajawal','changa','elmissiri','lateef','scheherazadenew','arefruqaa','reemkufi','lalezar','lemonada','mada','inter','lato','oswald','raleway','merriweather','playfairdisplay','ubuntu','bebasneue']
ledger=[]
for family in families:
 try:
  url='https://api.github.com/repos/google/fonts/contents/ofl/'+family
  data=json.load(urllib.request.urlopen(url,timeout=15))
  fonts=sorted([x for x in data if x['name'].endswith('.ttf')],key=lambda x:('Italic' in x['name'] or 'italic' in x['name'], 'Regular' not in x['name'], x['name']))
  license=next(x for x in data if x['name']=='OFL.txt')
  # Download license before admitting font to app collection.
  urllib.request.urlretrieve(license['download_url'],root/'licenses'/(family+'-OFL.txt'))
  f=fonts[0];urllib.request.urlretrieve(f['download_url'],root/'fonts'/(family+'.ttf'))
  ledger.append({'family':family,'file':family+'.ttf','source':f['download_url'],'license':license['download_url']})
  print(family,'OK',flush=True)
 except Exception as e: print(family,type(e).__name__,str(e),flush=True)
(root/'fonts/catalog.json').write_text(json.dumps(ledger,ensure_ascii=False,indent=2))

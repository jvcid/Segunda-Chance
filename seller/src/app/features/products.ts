import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { SellerAuth } from '../core/auth.service';
import { Category, Listing, SellerCatalog, catalogError } from '../core/catalog.service';
import { SellerStore } from '../core/store';
import { Product, ProductInput, centsFromPrice, money } from '../core/models';

const emptyDraft=():ProductInput=>({sku:'',title:'',description:'',kind:'PHYSICAL',category:'Eletrônicos',priceCents:0,stock:1,status:'DRAFT'});
@Component({selector:'sc-products',imports:[FormsModule],templateUrl:'./products.html'})
export class Products {
  private readonly auth = inject(SellerAuth);
  private readonly catalog = inject(SellerCatalog);
  readonly store=inject(SellerStore);
  readonly demo = this.auth.session()?.mode === 'demo';
  readonly money=money;
  readonly search=signal('');
  readonly filter=signal('ALL');
  readonly editing=signal<string|number|null>(null);
  readonly showForm=signal(false);
  readonly error=signal('');
  readonly notice=signal('');
  readonly listings = signal<Listing[]>([]);
  readonly categories = signal<Category[]>([]);
  readonly loading = signal(false);
  readonly loadError = signal('');
  readonly saving = signal(false);
  readonly maxListingPrice = 99999999.99;
  readonly listingStatus: Record<Listing['status'], string> = {
    DISPONIVEL: 'Disponível', RESERVADO: 'Reservado', FINALIZADO: 'Finalizado',
  };
  readonly visibleListings = computed(() => {
    const search = this.search().trim().toLowerCase();
    return this.listings().filter(listing => listing.titulo.toLowerCase().includes(search));
  });
  draft:ProductInput=emptyDraft();
  price=0;
  categoryId: number | null = null;
  readonly filtered=()=>this.store.products().filter(p=>(this.filter()==='ALL'||p.status===this.filter()) && (p.title+' '+p.sku).toLowerCase().includes(this.search().toLowerCase()));

  constructor() {
    if (!this.demo) void this.loadCatalog();
  }

  async loadCatalog(): Promise<void> {
    this.loadError.set('');
    this.loading.set(true);
    try {
      const [listings, categories] = await Promise.all([this.catalog.list(), this.catalog.categories()]);
      this.listings.set(listings.filter(listing => listing.tipo === 'VENDA'));
      this.categories.set(categories);
    } catch (error) {
      this.loadError.set(catalogError(error, 'Não foi possível carregar os produtos e categorias.'));
    } finally {
      this.loading.set(false);
    }
  }

  add(){this.editing.set(null);this.draft=emptyDraft();this.price=0;this.categoryId=null;this.error.set('');this.showForm.set(true);}
  edit(p:Product){this.editing.set(p.id);this.draft={sku:p.sku,title:p.title,description:p.description,kind:p.kind,category:p.category,priceCents:p.priceCents,stock:p.stock,status:p.status};this.price=p.priceCents/100;this.error.set('');this.showForm.set(true);}
  editListing(listing: Listing) {
    this.add();
    this.editing.set(listing.id);
    this.draft.title = listing.titulo;
    this.draft.description = listing.descricao;
    this.price = listing.preco ?? 0;
    this.categoryId = listing.categoryId;
  }

  closeForm() {
    if (!this.saving()) this.showForm.set(false);
  }

  save(){
    if (!this.demo) {
      void this.saveListing();
      return;
    }
    this.error.set('');this.notice.set('');
    try{this.draft.priceCents=centsFromPrice(Number(this.price));this.store.saveProduct(this.draft,this.editing()?.toString());this.showForm.set(false);this.notice.set('Produto salvo com sucesso.');}
    catch(e){this.error.set(e instanceof Error?e.message:'Não foi possível salvar o produto.');}
  }

  private async saveListing(): Promise<void> {
    if (this.saving()) return;
    this.error.set('');
    this.notice.set('');
    const titulo = this.draft.title.trim();
    const descricao = this.draft.description.trim();
    const categoryId = this.categoryId;
    if (!titulo || titulo.length > 100 || !descricao) {
      this.error.set('Preencha o título (até 100 caracteres) e a descrição do produto.');
      return;
    }
    if (categoryId === null || !this.categories().some(category => category.id === categoryId)) {
      this.error.set('Selecione uma categoria.');
      return;
    }
    let preco: number;
    try {
      preco = centsFromPrice(Number(this.price), this.maxListingPrice) / 100;
    } catch (error) {
      this.error.set(error instanceof Error ? error.message : 'Informe um preço válido.');
      return;
    }
    const editing = this.editing();
    const id = typeof editing === 'number' ? editing : null;
    this.saving.set(true);
    try {
      const saved = await this.catalog.save({ titulo, descricao, categoryId, preco, tipo: 'VENDA' }, id);
      this.listings.update(listings => id === null
        ? [saved, ...listings]
        : listings.map(listing => listing.id === id ? saved : listing));
      this.showForm.set(false);
      this.notice.set(id === null ? 'Produto publicado com sucesso.' : 'Produto atualizado com sucesso.');
    } catch (error) {
      this.error.set(catalogError(error, 'Não foi possível salvar o produto. Tente novamente.'));
    } finally {
      this.saving.set(false);
    }
  }
  remove(p:Product){
    if(!confirm(`Excluir o produto "${p.title}"?`))return;
    try{this.store.removeProduct(p.id);this.notice.set('Produto excluído.');this.error.set('');}
    catch(e){this.error.set(e instanceof Error?e.message:'Não foi possível excluir.');}
  }
  toggle(p:Product){
    try{this.store.saveProduct({sku:p.sku,title:p.title,description:p.description,kind:p.kind,category:p.category,priceCents:p.priceCents,stock:p.stock,status:p.status==='PUBLISHED'?'PAUSED':'PUBLISHED'},p.id);this.notice.set('Status atualizado.');this.error.set('');}
    catch(e){this.error.set(e instanceof Error?e.message:'Não foi possível atualizar.');}
  }
}

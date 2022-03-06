(ns aoc.y2020.d24)

(defn move [pos dir]
  (case dir
    "e" (-> pos (update :ew + 2))
    "se" (-> pos (update :ns - 1) (update :ew + 1))
    "sw" (-> pos (update :ns - 1) (update :ew - 1))
    "w" (-> pos (update :ew - 2))
    "nw" (-> pos (update :ns + 1) (update :ew - 1))
    "ne" (-> pos (update :ns + 1) (update :ew + 1))
    (throw (ex-info "bad direction" {:dir dir :pos pos}))))

(defn move-to-tile [line]
  (let [steps (re-seq #"e|se|sw|w|nw|ne" line)]
    (reduce move {:ns 0 :ew 0} steps)))

(defn initial-tiles [lines]
  (reduce (fn [tiles line]
            (let [tile (move-to-tile line)]
              (if (contains? tiles tile)
                (disj tiles tile)
                (conj tiles tile))))
          #{}
          lines))

(defn neighbors [pos]
  (map (partial move pos) ["e" "se" "sw" "w" "nw" "ne"]))

(defn step [tiles]
  (let [candidates (reduce (fn [pos->nbrs pos]
                             (reduce (fn [pos->nbrs pos]
                                       (update pos->nbrs pos (fnil inc 0)))
                                     pos->nbrs
                                     (neighbors pos)))
                           {}
                           tiles)]
    (reduce-kv (fn [new-tiles pos nbrs]
                 (if (contains? tiles pos)
                   (if (<= 1 nbrs 2)
                     (conj new-tiles pos)
                     new-tiles)
                   (if (= nbrs 2)
                     (conj new-tiles pos)
                     new-tiles)))
               #{}
               candidates)))

(defn part-1 [lines]
  (count (initial-tiles lines)))

(defn part-2 [lines days]
  (let [tiles (initial-tiles lines)]
    (->> tiles
         (iterate step)
         (drop days)
         first
         count)))

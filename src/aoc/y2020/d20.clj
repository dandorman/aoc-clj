(ns aoc.y2020.d20
  (:require [aoc.y2020.utils :as u]
            [clojure.set :as set]
            [clojure.string :as str]))

(defn parse-tile [tile-str]
  (let [[id-line & img] (str/split-lines tile-str)
        id (Long/parseLong (re-find #"\d+" id-line))
        rows (mapv vec img)
        cols (apply mapv vector rows)
        [top bottom] ((juxt first peek) rows)
        [left right] ((juxt first peek) cols)
        borders [top right bottom left]
        border-set (->> borders
                        (map (comp vec reverse))
                        (concat borders)
                        (into #{}))
        img-cropped (->> img rest butlast (mapv (comp vec butlast rest)))]
    {:id id
     :img img-cropped
     :borders borders
     :border-set border-set}))

(defn part-1 [input]
  (let [tiles (->> (str/split input #"\n\n")
                   (map parse-tile))
        tile->matches (reduce (fn [tile->matches {:keys [id border-set]}]
                                (assoc
                                  tile->matches
                                  id
                                  (->> tiles
                                       (filter #(not= id (:id %)))
                                       (filter #(seq (set/intersection border-set (:border-set %)))))))
                              {}
                              tiles)]
    (->> tile->matches
         (filter (fn [[_ matches]] (= 2 (count matches))))
         (map first)
         (reduce *))))

(defn side->border [borders]
  (zipmap [:top :right :bottom :left] borders))

(defn img-flipv [img]
  (-> img reverse vec))

(defn tile-flipv [{:keys [borders img] :as tile}]
  (let [[top right bottom left] borders]
    (assoc tile :borders [bottom
                          (-> right reverse vec)
                          top
                          (-> left reverse vec)]
                :img (img-flipv img))))

(defn img-rotate-right [img]
  (vec (mapv reverse (apply mapv vector img))))

(defn tile-rotate-right [{:keys [borders img] :as tile}]
  (let [[top right bottom left] borders]
    (assoc tile :borders [(-> left reverse vec)
                          top
                          (-> right reverse vec)
                          bottom]
                :img (img-rotate-right img))))

(def top first)

(defn align-neighbor [{[row col] :pos :as tile} neighbor]
  (if (:pos neighbor)
    neighbor
    (first
      (for [[side border] (side->border (:borders tile))
            nbr (concat (->> neighbor (iterate tile-rotate-right) (take 4))
                        (->> neighbor tile-flipv (iterate tile-rotate-right) (take 4)))
            :when (= border (-> nbr :borders top))]
        (case side
          :top (-> nbr
                   tile-flipv
                   (assoc :pos [row (dec col)]))
          :right (-> nbr
                     tile-flipv
                     tile-rotate-right
                     (assoc :pos [(inc row) col]))
          :bottom (-> nbr
                      (assoc :pos [row (inc col)]))
          :left (-> nbr
                    tile-rotate-right
                    (assoc :pos [(dec row) col])))))))

(defn place-tile [id->tile placed id]
  (let [tile (id->tile id)
        neighbors (-> tile
                      :neighbors
                      set
                      (set/difference placed)
                      (->> (map id->tile)
                           (map #(align-neighbor tile %))))]
    (reduce (fn [m {:keys [id] :as nbr}]
              (assoc m id nbr))
            id->tile
            neighbors)))

(defn place-tiles [id->tile placed to-place]
  (if (seq to-place)
    (let [id (first to-place)
          remaining (disj to-place id)]
      (recur
        (place-tile id->tile placed id)
        (conj placed id)
        (set/difference (set/union remaining (-> id id->tile :neighbors set))
                        placed)))
    id->tile))

; the horizontal length of the sea monster
(def monster-length 20)
; the number of visible sea monster "pieces"
(def monster-size 15)

; "                  # "
(defn top? [row]
  (= \# (nth row 18)))

; "#    ##    ##    ###"
(defn middle? [row]
  (= \#
     (nth row 0)
     (nth row 5)
     (nth row 6)
     (nth row 11)
     (nth row 12)
     (nth row 17)
     (nth row 18)
     (nth row 19)))

; " #  #  #  #  #  #   "
(defn bottom? [row]
  (= \#
     (nth row 1)
     (nth row 4)
     (nth row 7)
     (nth row 10)
     (nth row 13)
     (nth row 16)))

(defn sea-monsters [img]
  (for [row (range (- (count img) 3))
        col (range (- (count (nth img row)) monster-length))
        :let [[top mid bot] (->> img (drop row) (take 3) (map #(->> % (drop col) vec)))]
        :when (and (top? top) (middle? mid) (bottom? bot))]
    [row col]))

(defn reconstruct [id->tile]
  (let [tiles (vals id->tile)
        positions (map :pos tiles)
        pos->tile (u/index-by :pos tiles)
        cols (map first positions)
        rows (map second positions)
        min-row (apply min rows)
        max-row (apply max rows)
        min-col (apply min cols)
        max-col (apply max cols)]
    (reduce (fn [full-img row]
              (let [row-tiles (map :img (map #(pos->tile [% row]) (range min-col (inc max-col))))
                    combined (apply map (fn [& args] (apply concat args)) row-tiles)]
                (concat full-img combined)))
            []
            (range min-row (inc max-row)))))

(defn part-2 [input]
  (let [tiles (->> (str/split input #"\n\n")
                   (map parse-tile))
        id->matching-ids (reduce (fn [tile->matches {:keys [id border-set]}]
                                   (assoc
                                     tile->matches
                                     id
                                     (->> tiles
                                          (filter #(not= id (:id %)))
                                          (filter #(seq (set/intersection border-set (:border-set %))))
                                          (map :id))))
                                 {}
                                 tiles)
        id->tile (u/index-by :id tiles)
        id->tile (reduce-kv (fn [m id matching]
                              (assoc-in m [id :neighbors] matching))
                            id->tile
                            id->matching-ids)
        id->tile (let [[id _] (first id->matching-ids)]
                   (place-tiles (assoc-in id->tile [id :pos] [0 0]) #{} #{id}))
        img (reconstruct id->tile)
        imgs (concat (->> img (iterate img-rotate-right) (take 4))
                     (->> img img-flipv (iterate img-rotate-right) (take 4)))
        monster-count (count (some #(seq (sea-monsters %)) imgs))
        wave-count (->> img flatten (filter #{\#}) count)]
    (- wave-count (* monster-count monster-size))))

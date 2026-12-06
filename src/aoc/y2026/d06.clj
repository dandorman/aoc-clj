(ns aoc.y2026.d06
  (:require
    [aoc.util :as u]
    [clojure.math :as math]
    [clojure.set :as set]
    [clojure.string :as str]
    [net.cgrand.xforms :as x]))

(defn parse-line [conns line]
  (let [[node others] (str/split line #"-")
        others (str/split others #",")]
    (reduce (fn [conns other]
              (-> conns
                  (update node (fnil conj #{}) other)
                  (update other (fnil conj #{}) node)))
            conns
            others)))

(defn parse-input [input]
  (->> input
       str/split-lines
       (reduce parse-line {})))

(defn traverse-grid [{:keys [grid conns pos size visited] :as state}]
  (let [node (get-in grid pos)
        right-pos (update pos 1 inc)
        down-pos (update pos 0 inc)
        right (get-in grid right-pos)
        down (get-in grid down-pos)]
    (cond
      (and right down)
      (let [right-neighbors (-> (get conns right))
            down-neighbors (-> (get conns down))
            common (-> (set/intersection right-neighbors down-neighbors)
                       (set/difference visited)
                       (disj node)
                       first)
            right-neighbor (first (disj right-neighbors node common))
            down-neighbor (first (disj down-neighbors node common))
            grid' (-> grid
                      (assoc-in (mapv inc pos) common)
                      (cond-> (and right-neighbor (< (count (get grid (first pos))) size))
                              (update (first pos) conj right-neighbor)

                              (and down-neighbor (< (count grid) size))
                              (update (+ 2 (first pos)) (fnil conj []) down-neighbor)))]
        (-> state
            (assoc :grid grid'
                   :pos (update pos 1 inc)
                   :visited (conj visited node))))

      down
      (-> state
          (assoc :pos [(-> pos first inc) 0])
          (update :visited conj node))


      :else
      (-> state
          (update :visited conj node)
          (dissoc :pos)))))

(defn construct-grid [conns]
  (let [size (long (math/sqrt (count conns)))
        [corner neighbors] (->> conns
                                (filter (fn [[_ v]] (= 2 (count v))))
                                first)
        [a b] (seq neighbors)
        state {:grid [[corner a] [b]]
               :conns conns
               :pos [0 0]
               :visited #{}
               :size size}]
    (->> state
         (iterate traverse-grid)
         (drop-while :pos)
         first
         :grid)))

(defn part-1 [input]
  (let [conns (parse-input input)
        grid (construct-grid conns)
        center (quot (count grid) 2)]
    (Long/parseLong (get-in grid [center center]))))

(defn ->grid-map [grid]
  (into {}
        (x/for [row (range (count grid))
                col (range (count (nth grid row)))]
          [(get-in grid [row col]) [col row]])))

(defn part-2 [input check-coords check-id]
  (let [conns (parse-input input)
        grid (construct-grid conns)]
    (->> (concat (->> grid (iterate u/rotate-grid) (take 4))
                 (->> grid u/flip-grid (iterate u/rotate-grid) (take 4)))
         (keep (fn [grid]
                 (let [grid-map (->grid-map grid)
                       [x y] (get grid-map "1")
                       [check-x check-y] (get check-coords "1")
                       dx (- check-x x)
                       dy (- check-y y)
                       transform #(-> % (update 0 + dx) (update 1 + dy))]
                   (when (every? (fn [[id coords]]
                                   (= coords (-> grid-map (get id) transform)))
                                 check-coords)
                     (str/join "," (-> grid-map (get check-id) transform))))))
         first)))

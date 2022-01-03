(ns aoc.y2021.d22
  (:require [clojure.string :as str]))

(defn parse-line [line]
  (let [[_ on-off] (re-find #"^(on|off)\s" line)
        [[x1 x2] [y1 y2] [z1 z2]] (->> line
                                       (re-seq #"-?\d+")
                                       (map #(Long/parseLong %))
                                       (partition 2))]
    [on-off [[x1 y1 z1] [(inc x2) (inc y2) (inc z2)]]]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (map parse-line)))

(defn reactor-range [mn mx]
  (range (max mn -50) (min mx 51)))

(defn part-1 [input]
  (->> input
       parse-input
       (reduce (fn [cubes [op [[x-min y-min z-min] [x-max y-max z-max]]]]
                 (let [f ({"on" conj! "off" disj!} op)]
                   (reduce #(f %1 %2)
                           cubes
                           (for [x (reactor-range x-min x-max)
                                 y (reactor-range y-min y-max)
                                 z (reactor-range z-min z-max)]
                             [x y z]))))
               (transient #{}))
       persistent!
       count))

(defn intersect [[[ax1 ay1 az1] [ax2 ay2 az2]] [[bx1 by1 bz1] [bx2 by2 bz2]]]
  (when-not (or (<= ax2 bx1) (<= bx2 ax1)
                (<= ay2 by1) (<= by2 ay1)
                (<= az2 bz1) (<= bz2 az1))
    (let [left (max ax1 bx1)
          right (min ax2 bx2)
          bottom (max ay1 by1)
          top (min ay2 by2)
          back (max az1 bz1)
          front (min az2 bz2)]
      [[left bottom back] [right top front]])))

(defn volume [[[x1 y1 z1] [x2 y2 z2]]]
  (* (- x2 x1) (- y2 y1) (- z2 z1)))

(defn splode [[[ax1 ay1 az1] [ax2 ay2 az2]] [[bx1 by1 bz1] [bx2 by2 bz2] :as b]]
  (for [[x1 x2] (partition 2 1 [ax1 bx1 bx2 ax2])
        [y1 y2] (partition 2 1 [ay1 by1 by2 ay2])
        [z1 z2] (partition 2 1 [az1 bz1 bz2 az2])
        :let [cube [[x1 y1 z1] [x2 y2 z2]]]
        :when (and (not= b cube)
                   (< 0 (volume cube)))]
    cube))

(defmulti step (fn [_ [op]] op))

(defmethod step "on"
  [cubes [_ new-cube]]
  (loop [[cube & other-cubes] cubes
         new-cubes [new-cube]]
    (if cube
      (recur
        other-cubes
        (mapcat (fn [new-cube]
                  (if-let [i (intersect cube new-cube)]
                    (splode new-cube i)
                    [new-cube]))
                new-cubes))
      (into cubes new-cubes))))

(defmethod step "off"
  [cubes [_ new-cube]]
  (->> cubes
       (mapcat (fn [cube]
                 (if-let [i (intersect cube new-cube)]
                   (splode cube i)
                   [cube])))
       (into #{})))

(defmethod step :default
  [_ [op]]
  (throw (ex-info "invalid op" {:op op})))

(defn part-2 [input]
  (let [[[_ init] & ops] (parse-input input)
        init #{init}]
    (->> ops
         (reduce step init)
         (transduce (map volume) +))))

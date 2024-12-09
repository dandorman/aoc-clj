(ns aoc.y2024.d09
  (:require
    [aoc.util :as u]
    [clojure.string :as str]))

;; part 1

(defn parse-input [input]
  (let [sizes (->> input
                   str/trim-newline
                   (map u/char->long))]
    (loop [type :file
           file-id 0
           [size & sizes'] sizes
           disk []]
      (if (nil? size)
        disk
        (recur (if (= type :file) :free-space :file)
               (cond-> file-id (= type :file) inc)
               sizes'
               (into disk (repeat size (when (= type :file) file-id))))))))

(defn part-1 [input]
  (let [disk (parse-input input)]
    (loop [disk disk
           to (u/index-of nil? disk)
           from (u/last-index-of some? disk)]
      (if (<= from to)
        (reduce (fn [checksum idx]
                  (if-let [file-id (nth disk idx)]
                    (+ checksum (* idx file-id))
                    checksum))
                0
                (range (count disk)))
        (let [disk' (-> disk
                        (assoc to (nth disk from))
                        (assoc from nil))]
          (recur disk'
                 (u/index-of nil? (inc to) disk')
                 (u/last-index-of some? (dec from) disk')))))))

;; part 2

(defn parse-input-2 [input]
  (let [sizes (->> input
                   str/trim-newline
                   (map u/char->long))
        disk (->> sizes
                  (partition-all 2)
                  (map-indexed (fn [idx [file-size free-space]]
                                 {:id idx
                                  :size file-size
                                  :free-space (or free-space 0)
                                  :prev (when (< 0 idx) (dec idx))
                                  :next (inc idx)}))
                  (into []))
        disk (assoc-in disk [(dec (count disk)) :next] nil)]
    (reduce (fn [m {id :id :as node}]
              (assoc m id node))
            {}
            disk)))

(defn move-node [disk node]
  (let [prev (disk (:prev node))]
    (loop [target (disk 0)]
      (cond
        (= (:id target) (:id node))
        disk

        (<= (:size node) (:free-space target))
        (if (= (:id target) (:prev node))
          (-> disk
              (update (:id node) #(update % :free-space + (:free-space target)))
              (update (:id target) #(assoc % :free-space 0)))
          (-> disk
              (update (:id node) #(-> %
                                      (assoc :prev (:id target))
                                      (assoc :next (:next target))
                                      (assoc :free-space (- (:free-space target) (:size node)))))
              (update (:id target) #(-> %
                                        (assoc :next (:id node))
                                        (assoc :free-space 0)))
              (update (:id prev) #(-> %
                                      (assoc :next (:next node))
                                      (update :free-space + (:size node) (:free-space node))))
              (update (:next target) #(assoc % :prev (:id node)))
              (cond-> (:next node) (update (:next node) #(assoc % :prev (:prev node))))))

        :else
        (recur (disk (:next target)))))))

(defn print-disk [disk]
  (loop [node (disk 0)
         s ""]
    (if (nil? node)
      (println s)
      (recur (disk (:next node))
             (str s (apply str (repeat (:size node) (:id node)))
                  (apply str (repeat (:free-space node) \.)))))))

(defn checksum [disk]
  (loop [sum 0
         idx 0
         {:keys [id size free-space] :as node} (disk 0)]
    (if (nil? node)
      sum
      (let [idx' (+ idx size free-space)
            checksum (reduce (fn [cs i]
                               (+' cs (*' i id)))
                             sum
                             (range idx (+ idx size)))]
        (recur checksum
               idx'
               (disk (:next node)))))))

(defn part-2 [input]
  (let [disk (parse-input-2 input)]
    (loop [disk disk
           current (disk (dec (count disk)))]
      (if (:prev current)
        (let [disk (move-node disk current)]
          (recur disk (disk (dec (:id current)))))
        (checksum disk)))))
